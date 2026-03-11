package com.allo.finance.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.Map;

/**
 * Unified API response wrapper.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse {

    private boolean success;
    private String resourceType;
    private Map<String, Object> data;
    private String error;
    private String timestamp;

    public ApiResponse() {
        this.timestamp = Instant.now().toString();
    }

    public static ApiResponse ok(String resourceType, Map<String, Object> data) {
        ApiResponse r = new ApiResponse();
        r.success = true;
        r.resourceType = resourceType;
        r.data = data;
        return r;
    }

    public static ApiResponse error(String message) {
        ApiResponse r = new ApiResponse();
        r.success = false;
        r.error = message;
        return r;
    }

    public boolean isSuccess() { return success; }
    public String getResourceType() { return resourceType; }
    public Map<String, Object> getData() { return data; }
    public String getError() { return error; }
    public String getTimestamp() { return timestamp; }
}
