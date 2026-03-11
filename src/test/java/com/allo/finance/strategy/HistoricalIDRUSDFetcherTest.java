package com.allo.finance.strategy;

import com.allo.finance.config.FrankfurterProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HistoricalIDRUSDFetcherTest {

    @Mock private WebClient webClient;
    @Mock private WebClient.RequestHeadersUriSpec<?> requestHeadersUriSpec;
    @Mock private WebClient.RequestHeadersSpec<?> requestHeadersSpec;
    @Mock private WebClient.ResponseSpec responseSpec;

    private HistoricalIDRUSDFetcher fetcher;
    private FrankfurterProperties properties;

    @BeforeEach
    void setUp() {
        properties = new FrankfurterProperties();
        properties.setHistoricalStartDate("2024-01-01");
        properties.setHistoricalEndDate("2024-01-05");
        fetcher = new HistoricalIDRUSDFetcher(webClient, properties);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Test
    void fetchData_shouldReturnHistoricalDataWithResourceType() {
        Map<String, Object> ratesPerDate = new HashMap<>();
        ratesPerDate.put("2024-01-02", Map.of("USD", 0.000064));
        ratesPerDate.put("2024-01-03", Map.of("USD", 0.000063));

        Map<String, Object> apiResponse = new HashMap<>();
        apiResponse.put("base", "IDR");
        apiResponse.put("rates", ratesPerDate);

        when(webClient.get()).thenReturn((WebClient.RequestHeadersUriSpec) requestHeadersUriSpec);
        when(((WebClient.RequestHeadersUriSpec) requestHeadersUriSpec).uri(anyString())).thenReturn((WebClient.RequestHeadersSpec) requestHeadersSpec);
        when(((WebClient.RequestHeadersSpec) requestHeadersSpec).retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class))).thenReturn(Mono.just(apiResponse));

        Map<String, Object> result = fetcher.fetchData();

        assertThat(result).isNotNull();
        assertThat(result.get("resource_type")).isEqualTo(HistoricalIDRUSDFetcher.RESOURCE_TYPE);
        assertThat(result.get("date_range")).isEqualTo("2024-01-01 to 2024-01-05");
        assertThat(result).containsKey("rates");
    }

    @Test
    void getResourceType_shouldReturnCorrectKey() {
        assertThat(fetcher.getResourceType()).isEqualTo("historical_idr_usd");
    }
}
