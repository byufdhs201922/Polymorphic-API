package com.allo.finance.controller;

import com.allo.finance.dto.ApiResponse;
import com.allo.finance.service.FinanceDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST Controller exposing the single finance data endpoint.
 *
 * The controller delegates entirely to FinanceDataService,
 * which uses a map-based strategy registry (no if/else here).
 */
@RestController
@RequestMapping("/api/finance")
public class FinanceController {

    private static final Logger log = LoggerFactory.getLogger(FinanceController.class);

    private final FinanceDataService financeDataService;

    public FinanceController(FinanceDataService financeDataService) {
        this.financeDataService = financeDataService;
    }

    /**
     * GET /api/finance/data/{resourceType}
     *
     * @param resourceType one of: latest_idr_rates, historical_idr_usd, supported_currencies
     * @return JSON response with the requested data
     */
    @GetMapping("/data/{resourceType}")
    public ResponseEntity<ApiResponse> getFinanceData(@PathVariable String resourceType) {
        log.info("Request received for resourceType: {}", resourceType);
        try {
            Map<String, Object> data = financeDataService.getData(resourceType);
            return ResponseEntity.ok(ApiResponse.ok(resourceType, data));
        } catch (IllegalArgumentException e) {
            log.warn("Invalid resourceType requested: {}", resourceType);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        } catch (IllegalStateException e) {
            log.error("Data store error for resourceType '{}': {}", resourceType, e.getMessage());
            return ResponseEntity.internalServerError().body(ApiResponse.error(e.getMessage()));
        }
    }
}
