package com.allo.finance.service;

import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Thread-safe, write-once in-memory data store for finance resources.
 *
 * Data is populated exactly once by the ApplicationRunner on startup.
 * After initialization, the store becomes effectively immutable:
 * subsequent write attempts are rejected with an exception.
 *
 * Uses Collections.unmodifiableMap to prevent runtime mutations
 * and AtomicBoolean to ensure the initialization flag is updated atomically.
 */
@Component
public class FinanceDataStore {

    private volatile Map<String, Map<String, Object>> dataStore;
    private final AtomicBoolean initialized = new AtomicBoolean(false);

    /**
     * Initializes the store. Can only be called once.
     * Thread-safety is achieved via volatile + AtomicBoolean CAS.
     *
     * @param data the aggregated resource data keyed by resourceType
     * @throws IllegalStateException if called more than once
     */
    public void initialize(Map<String, Map<String, Object>> data) {
        if (!initialized.compareAndSet(false, true)) {
            throw new IllegalStateException("FinanceDataStore has already been initialized and is immutable.");
        }
        this.dataStore = Collections.unmodifiableMap(data);
    }

    /**
     * Retrieves stored data for the given resourceType.
     *
     * @param resourceType one of: latest_idr_rates, historical_idr_usd, supported_currencies
     * @return the data map, or null if the key does not exist
     * @throws IllegalStateException if called before initialization
     */
    public Map<String, Object> get(String resourceType) {
        if (!initialized.get()) {
            throw new IllegalStateException("FinanceDataStore has not been initialized yet.");
        }
        return dataStore.get(resourceType);
    }

    public boolean isInitialized() {
        return initialized.get();
    }
}
