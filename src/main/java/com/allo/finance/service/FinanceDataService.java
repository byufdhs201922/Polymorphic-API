package com.allo.finance.service;

import com.allo.finance.strategy.IDRDataFetcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service that orchestrates all IDRDataFetcher strategies and serves data from the in-memory store.
 */
@Service
public class FinanceDataService {

    private static final Logger log = LoggerFactory.getLogger(FinanceDataService.class);

    /**
     * Map-based strategy registry, auto-populated by Spring from all IDRDataFetcher beans.
     * Key = resourceType string, Value = corresponding fetcher implementation.
     * This eliminates if/else or switch logic entirely.
     */
    private final Map<String, IDRDataFetcher> fetcherRegistry;
    private final FinanceDataStore dataStore;

    public FinanceDataService(List<IDRDataFetcher> fetchers, FinanceDataStore dataStore) {
        this.dataStore = dataStore;
        this.fetcherRegistry = new HashMap<>();
        for (IDRDataFetcher fetcher : fetchers) {
            fetcherRegistry.put(fetcher.getResourceType(), fetcher);
            log.info("Registered fetcher strategy: {}", fetcher.getResourceType());
        }
    }

    /**
     * Loads all resources using their respective strategies and stores results in the data store.
     * Called exactly once by the ApplicationRunner on startup.
     */
    public void loadAllData() {
        log.info("Loading all finance data from external API...");
        Map<String, Map<String, Object>> allData = new HashMap<>();

        for (Map.Entry<String, IDRDataFetcher> entry : fetcherRegistry.entrySet()) {
            String resourceType = entry.getKey();
            IDRDataFetcher fetcher = entry.getValue();
            try {
                log.info("Fetching resource: {}", resourceType);
                Map<String, Object> data = fetcher.fetchData();
                allData.put(resourceType, data);
                log.info("Successfully loaded resource: {}", resourceType);
            } catch (Exception e) {
                log.error("Failed to load resource '{}': {}", resourceType, e.getMessage(), e);
                throw new RuntimeException("Startup data load failed for resource: " + resourceType, e);
            }
        }

        dataStore.initialize(allData);
        log.info("All {} finance resources loaded and stored successfully.", allData.size());
    }

    /**
     * Serves cached data for the given resourceType.
     * No external API call is made here — data comes from the in-memory store only.
     *
     * @param resourceType the requested resource
     * @return data map
     * @throws IllegalArgumentException if resourceType is unknown
     */
    public Map<String, Object> getData(String resourceType) {
        if (!fetcherRegistry.containsKey(resourceType)) {
            throw new IllegalArgumentException(
                    "Unknown resourceType: '" + resourceType + "'. Valid types: " + fetcherRegistry.keySet());
        }

        Map<String, Object> data = dataStore.get(resourceType);
        if (data == null) {
            throw new IllegalStateException("Data for resource '" + resourceType + "' was not loaded.");
        }
        return data;
    }
}
