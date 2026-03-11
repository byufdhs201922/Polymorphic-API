package com.allo.finance.runner;

import com.allo.finance.service.FinanceDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * ApplicationRunner that pre-loads all finance data from the external Frankfurter API
 * exactly once when the Spring Boot application context is fully initialized.
 *
 * Using ApplicationRunner (rather than @PostConstruct) ensures that the entire Spring context,
 * including all beans and dependency injection, is ready before data loading begins.
 *s This prevents partial-initialization issues that can occur with @PostConstruct.
 */
@Component
public class FinanceDataRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(FinanceDataRunner.class);

    private final FinanceDataService financeDataService;

    public FinanceDataRunner(FinanceDataService financeDataService) {
        this.financeDataService = financeDataService;
    }

    @Override
    public void run(ApplicationArguments args) {
        log.info("=== FinanceDataRunner: Starting initial data ingestion ===");
        try {
            financeDataService.loadAllData();
            log.info("=== FinanceDataRunner: Data ingestion complete. Application ready to serve requests. ===");
        } catch (Exception e) {
            log.error("=== FinanceDataRunner: CRITICAL - Data ingestion failed on startup: {} ===", e.getMessage(), e);
            throw e; // Propagate to fail-fast: don't serve stale/empty data
        }
    }
}
