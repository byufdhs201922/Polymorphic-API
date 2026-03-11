package com.allo.finance.strategy;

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
class SupportedCurrenciesFetcherTest {

    @Mock private WebClient webClient;
    @Mock private WebClient.RequestHeadersUriSpec<?> requestHeadersUriSpec;
    @Mock private WebClient.RequestHeadersSpec<?> requestHeadersSpec;
    @Mock private WebClient.ResponseSpec responseSpec;

    private SupportedCurrenciesFetcher fetcher;

    @BeforeEach
    void setUp() {
        fetcher = new SupportedCurrenciesFetcher(webClient);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Test
    void fetchData_shouldReturnCurrenciesWithCountAndResourceType() {
        Map<String, Object> apiResponse = new HashMap<>();
        apiResponse.put("USD", "United States Dollar");
        apiResponse.put("EUR", "Euro");
        apiResponse.put("IDR", "Indonesian Rupiah");

        when(webClient.get()).thenReturn((WebClient.RequestHeadersUriSpec) requestHeadersUriSpec);
        when(((WebClient.RequestHeadersUriSpec) requestHeadersUriSpec).uri(anyString())).thenReturn((WebClient.RequestHeadersSpec) requestHeadersSpec);
        when(((WebClient.RequestHeadersSpec) requestHeadersSpec).retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class))).thenReturn(Mono.just(apiResponse));

        Map<String, Object> result = fetcher.fetchData();

        assertThat(result).isNotNull();
        assertThat(result.get("resource_type")).isEqualTo(SupportedCurrenciesFetcher.RESOURCE_TYPE);
        assertThat(result.get("total_count")).isEqualTo(3);
        assertThat(result).containsKey("currencies");
    }

    @Test
    void getResourceType_shouldReturnCorrectKey() {
        assertThat(fetcher.getResourceType()).isEqualTo("supported_currencies");
    }
}
