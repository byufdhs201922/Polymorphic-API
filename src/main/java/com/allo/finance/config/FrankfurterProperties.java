package com.allo.finance.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "frankfurter")
public class FrankfurterProperties {

    private String baseUrl;
    private String historicalStartDate;
    private String historicalEndDate;

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }

    public String getHistoricalStartDate() { return historicalStartDate; }
    public void setHistoricalStartDate(String historicalStartDate) {
        this.historicalStartDate = historicalStartDate;
    }

    public String getHistoricalEndDate() { return historicalEndDate; }
    public void setHistoricalEndDate(String historicalEndDate) {
        this.historicalEndDate = historicalEndDate;
    }
}
