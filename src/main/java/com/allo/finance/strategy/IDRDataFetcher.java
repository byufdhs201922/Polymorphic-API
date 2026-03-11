package com.allo.finance.strategy;

import java.util.Map;

/**
 * Strategy interface for fetching and transforming different IDR data resources.
 *
 * Each concrete implementation encapsulates the logic for one specific resource type,
 * making it easy to add new resource types without modifying existing code (Open/Closed Principle).
 */
public interface IDRDataFetcher {

    /**
     * Fetches data from the external Frankfurter API and returns it
     * as a structured Map ready to be stored in the in-memory cache.
     *
     * @return a Map representing the transformed data payload.
     */
    Map<String, Object> fetchData();

    /**
     * Returns the resource type key this strategy handles.
     * Used for map-based strategy lookup in the service layer.
     */
    String getResourceType();
}
