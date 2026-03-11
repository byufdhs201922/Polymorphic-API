package com.allo.finance.runner;

import com.allo.finance.service.FinanceDataService;
import com.allo.finance.service.FinanceDataStore;
import com.allo.finance.strategy.HistoricalIDRUSDFetcher;
import com.allo.finance.strategy.LatestIDRRatesFetcher;
import com.allo.finance.strategy.SupportedCurrenciesFetcher;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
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

    @MockBean
    private WebClient webClient;

    @MockBean
    private WebClient.RequestHeadersUriSpec<?> requestHeadersUriSpec;

    @MockBean
    private WebClient.RequestHeadersSpec<?> requestHeadersSpec;

    @MockBean
    private WebClient.ResponseSpec responseSpec;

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
