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
class LatestIDRRatesFetcherTest {

    @Mock private WebClient webClient;
    @Mock private WebClient.RequestHeadersUriSpec<?> requestHeadersUriSpec;
    @Mock private WebClient.RequestHeadersSpec<?> requestHeadersSpec;
    @Mock private WebClient.ResponseSpec responseSpec;

    private LatestIDRRatesFetcher fetcher;

    private static final String TEST_USERNAME = "allouser";

    @BeforeEach
    void setUp() {
        fetcher = new LatestIDRRatesFetcher(webClient, TEST_USERNAME);
    }

    @Test
    void calculateSpreadFactor_shouldReturnCorrectValue() {
        // "allouser" -> a=97, l=108, l=108, o=111, u=117, s=115, e=101, r=114 => sum=871
        // (871 % 1000) / 100000.0 = 0.00871
        double expected = (871 % 1000) / 100000.0;
        double actual = fetcher.calculateSpreadFactor(TEST_USERNAME);
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    void calculateSpreadFactor_shouldBeLowercaseInsensitive() {
        double lower = fetcher.calculateSpreadFactor("allouser");
        double upper = fetcher.calculateSpreadFactor("ALLOUSER");
        assertThat(lower).isEqualTo(upper);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Test
    void fetchData_shouldReturnDataWithUsdBuySpreadIDR() {
        Map<String, Object> rates = new HashMap<>();
        rates.put("USD", 0.000061);
        rates.put("EUR", 0.000056);

        Map<String, Object> apiResponse = new HashMap<>();
        apiResponse.put("base", "IDR");
        apiResponse.put("date", "2024-01-05");
        apiResponse.put("rates", rates);

        when(webClient.get()).thenReturn((WebClient.RequestHeadersUriSpec) requestHeadersUriSpec);
        when(((WebClient.RequestHeadersUriSpec) requestHeadersUriSpec).uri(anyString())).thenReturn((WebClient.RequestHeadersSpec) requestHeadersSpec);
        when(((WebClient.RequestHeadersSpec) requestHeadersSpec).retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class))).thenReturn(Mono.just(apiResponse));

        Map<String, Object> result = fetcher.fetchData();

        assertThat(result).isNotNull();
        assertThat(result.get("resource_type")).isEqualTo(LatestIDRRatesFetcher.RESOURCE_TYPE);

        @SuppressWarnings("unchecked")
        Map<String, Object> resultRates = (Map<String, Object>) result.get("rates");
        assertThat(resultRates).containsKey("USD_BuySpread_IDR");

        double usdRate = 0.000061;
        double spreadFactor = fetcher.calculateSpreadFactor(TEST_USERNAME);
        double expectedSpread = (1.0 / usdRate) * (1.0 + spreadFactor);
        assertThat((Double) resultRates.get("USD_BuySpread_IDR")).isCloseTo(expectedSpread, within(0.001));
    }

    @Test
    void getResourceType_shouldReturnCorrectKey() {
        assertThat(fetcher.getResourceType()).isEqualTo("latest_idr_rates");
    }
}
