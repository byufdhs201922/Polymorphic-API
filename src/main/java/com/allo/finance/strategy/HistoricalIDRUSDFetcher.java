package com.allo.finance.strategy;

import com.allo.finance.config.FrankfurterProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

/**
 * Strategy for fetching historical IDR to USD exchange rates for a defined date range.
 */
@Component
public class HistoricalIDRUSDFetcher implements IDRDataFetcher {

    private static final Logger log = LoggerFactory.getLogger(HistoricalIDRUSDFetcher.class);
    public static final String RESOURCE_TYPE = "historical_idr_usd";

    private final WebClient webClient;
    private final FrankfurterProperties properties;

    public HistoricalIDRUSDFetcher(WebClient webClient, FrankfurterProperties properties) {
        this.webClient = webClient;
        this.properties = properties;
    }

    @Override
    public Map<String, Object> fetchData() {
        String startDate = properties.getHistoricalStartDate();
        String endDate   = properties.getHistoricalEndDate();
        String uri = String.format("/%s..%s?from=IDR&to=USD", startDate, endDate);

        log.info("Fetching historical IDR/USD rates: {}", uri);

        Map<String, Object> apiResponse = webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                .block();

        if (apiResponse == null) {
            throw new IllegalStateException("Null response from historical endpoint: " + uri);
        }

        Map<String, Object> result = new HashMap<>(apiResponse);
        result.put("resource_type", RESOURCE_TYPE);
        result.put("date_range", startDate + " to " + endDate);
        return result;
    }

    @Override
    public String getResourceType() {
        return RESOURCE_TYPE;
    }
}
