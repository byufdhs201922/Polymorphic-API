package com.allo.finance.runner;

import com.allo.finance.service.FinanceDataService;
import com.allo.finance.service.FinanceDataStore;
import com.allo.finance.strategy.HistoricalIDRUSDFetcher;
import com.allo.finance.strategy.LatestIDRRatesFetcher;
import com.allo.finance.strategy.SupportedCurrenciesFetcher;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Integration test: verifies that ApplicationRunner successfully initializes
 * the FinanceDataStore before the application context is fully ready to serve requests.
 */
@SpringBootTest
class FinanceDataRunnerIntegrationTest {

    /**
     * Provides a fully stubbed WebClient mock so the ApplicationRunner can
     * complete its data-loading phase during context initialization without
     * making real HTTP calls.
     *
     * This configuration runs before the ApplicationRunner, unlike @BeforeEach,
     * which is why @MockBean with unstubbed stubs would fail here.
     */
    @TestConfiguration
    static class WebClientStubConfig {

        @Bean
        @Primary
        @SuppressWarnings({"unchecked", "rawtypes"})
        WebClient stubWebClient() {
            WebClient.RequestHeadersUriSpec uriSpec = mock(WebClient.RequestHeadersUriSpec.class);
            WebClient.RequestHeadersSpec headersSpec = mock(WebClient.RequestHeadersSpec.class);
            WebClient.ResponseSpec responseSpec = mock(WebClient.ResponseSpec.class);
            WebClient webClientMock = mock(WebClient.class);

            // Response 1: for HistoricalIDRUSDFetcher (called first)
            Map<String, Object> historicalRates = new HashMap<>();
            historicalRates.put("2024-01-02", Map.of("USD", 0.000064));
            historicalRates.put("2024-01-03", Map.of("USD", 0.000063));
            Map<String, Object> historicalResponse = new HashMap<>();
            historicalResponse.put("base", "IDR");
            historicalResponse.put("rates", historicalRates);

            // Response 2: for LatestIDRRatesFetcher (called second)
            Map<String, Object> latestRates = new HashMap<>();
            latestRates.put("USD", 0.000061);
            latestRates.put("EUR", 0.000056);
            Map<String, Object> latestResponse = new HashMap<>();
            latestResponse.put("base", "IDR");
            latestResponse.put("date", "2024-01-05");
            latestResponse.put("rates", latestRates);

            // Response 3: for SupportedCurrenciesFetcher (called third)
            Map<String, Object> currenciesResponse = new HashMap<>();
            currenciesResponse.put("USD", "United States Dollar");
            currenciesResponse.put("EUR", "Euro");
            currenciesResponse.put("IDR", "Indonesian Rupiah");

            when(webClientMock.get()).thenReturn(uriSpec);
            when(uriSpec.uri(anyString())).thenReturn(headersSpec);
            when(headersSpec.retrieve()).thenReturn(responseSpec);
            when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class)))
                    .thenReturn(Mono.just(historicalResponse), 
                               Mono.just(latestResponse), 
                               Mono.just(currenciesResponse));

            return webClientMock;
        }
    }

    @Autowired
    private FinanceDataStore financeDataStore;

    @Autowired
    private FinanceDataService financeDataService;

    @Test
    void dataStore_shouldBeInitializedAfterContextStarts() {
        // The ApplicationRunner runs before this test assertion.
        // If the store is not initialized, the app would have failed to start.
        assertThat(financeDataStore.isInitialized()).isTrue();
    }

    @Test
    void dataStore_shouldContainAllThreeResourceTypes() {
        Map<String, Object> latestData = financeDataStore.get(LatestIDRRatesFetcher.RESOURCE_TYPE);
        Map<String, Object> historicalData = financeDataStore.get(HistoricalIDRUSDFetcher.RESOURCE_TYPE);
        Map<String, Object> currenciesData = financeDataStore.get(SupportedCurrenciesFetcher.RESOURCE_TYPE);

        assertThat(latestData).isNotNull();
        assertThat(historicalData).isNotNull();
        assertThat(currenciesData).isNotNull();
    }

    @Test
    void financeDataService_shouldServeDataFromStore() {
        Map<String, Object> result = financeDataService.getData(LatestIDRRatesFetcher.RESOURCE_TYPE);
        assertThat(result).isNotNull();
        assertThat(result).containsKey("resource_type");
    }

    @Test
    void financeDataService_shouldThrowForUnknownResourceType() {
        assertThatThrownBy(() -> financeDataService.getData("unknown_type"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unknown resourceType");
    }
}
