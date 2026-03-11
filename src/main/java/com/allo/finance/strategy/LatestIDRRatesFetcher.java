package com.allo.finance.strategy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

/**
 * Strategy for fetching the latest IDR exchange rates.
 * Additionally calculates the unique USD_BuySpread_IDR field based on the
 * configured GitHub username's spread factor.
 */
@Component
public class LatestIDRRatesFetcher implements IDRDataFetcher {

    private static final Logger log = LoggerFactory.getLogger(LatestIDRRatesFetcher.class);
    public static final String RESOURCE_TYPE = "latest_idr_rates";

    private final WebClient webClient;
    private final String githubUsername;

    public LatestIDRRatesFetcher(WebClient webClient,
                                  @Value("${app.github-username}") String githubUsername) {
        this.webClient = webClient;
        this.githubUsername = githubUsername;
    }

    @Override
    public Map<String, Object> fetchData() {
        log.info("Fetching latest IDR rates from Frankfurter API...");

        Map<String, Object> apiResponse = webClient.get()
                .uri("/latest?base=IDR")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                .block();

        if (apiResponse == null) {
            throw new IllegalStateException("Null response from /latest?base=IDR");
        }

        Map<String, Object> result = new HashMap<>(apiResponse);

        // Calculate and inject USD_BuySpread_IDR
        @SuppressWarnings("unchecked")
        Map<String, Object> rates = (Map<String, Object>) apiResponse.get("rates");
        if (rates != null && rates.containsKey("USD")) {
            double rateUSD = toDouble(rates.get("USD"));
            double spreadFactor = calculateSpreadFactor(githubUsername);
            double usdBuySpreadIDR = (1.0 / rateUSD) * (1.0 + spreadFactor);

            log.info("GitHub username: {}, Spread Factor: {}, USD_BuySpread_IDR: {}",
                    githubUsername, spreadFactor, usdBuySpreadIDR);

            Map<String, Object> enrichedRates = new HashMap<>(rates);
            enrichedRates.put("USD_BuySpread_IDR", usdBuySpreadIDR);
            result.put("rates", enrichedRates);
        }

        result.put("resource_type", RESOURCE_TYPE);
        return result;
    }

    @Override
    public String getResourceType() {
        return RESOURCE_TYPE;
    }

    /**
     * Calculates spread factor from GitHub username.
     * Steps:
     *  1. Sum the Unicode (ASCII) values of all lowercase characters.
     *  2. spreadFactor = (sum % 1000) / 100000.0
     */
    public double calculateSpreadFactor(String username) {
        int unicodeSum = username.toLowerCase()
                .chars()
                .sum();
        return (unicodeSum % 1000) / 100000.0;
    }

    private double toDouble(Object val) {
        if (val instanceof Number) return ((Number) val).doubleValue();
        return Double.parseDouble(val.toString());
    }
}
