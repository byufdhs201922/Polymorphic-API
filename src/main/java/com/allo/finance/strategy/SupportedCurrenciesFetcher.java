package com.allo.finance.strategy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

/**
 * Strategy for fetching all supported currency symbols from Frankfurter API.
 */
@Component
public class SupportedCurrenciesFetcher implements IDRDataFetcher {

    private static final Logger log = LoggerFactory.getLogger(SupportedCurrenciesFetcher.class);
    public static final String RESOURCE_TYPE = "supported_currencies";

    private final WebClient webClient;

    public SupportedCurrenciesFetcher(WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public Map<String, Object> fetchData() {
        log.info("Fetching supported currencies from Frankfurter API...");

        Map<String, Object> apiResponse = webClient.get()
                .uri("/currencies")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                .block();

        if (apiResponse == null) {
            throw new IllegalStateException("Null response from /currencies");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("currencies", apiResponse);
        result.put("resource_type", RESOURCE_TYPE);
        result.put("total_count", apiResponse.size());
        return result;
    }

    @Override
    public String getResourceType() {
        return RESOURCE_TYPE;
    }
}
