package com.allo.finance.config;

import org.springframework.beans.factory.FactoryBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

/**
 * Custom FactoryBean to create and configure a WebClient instance.
 *
 * Using FactoryBean<T> provides a clear separation of client-construction concerns:
 * base URL, timeouts, and default headers are all encapsulated here,
 * rather than scattered across @Bean methods in a @Configuration class.
 * Spring manages the lifecycle and injects the configured WebClient wherever needed.
 */
@Component("webClientFactory")
public class WebClientFactoryBean implements FactoryBean<WebClient> {

    private final FrankfurterProperties properties;

    public WebClientFactoryBean(FrankfurterProperties properties) {
        this.properties = properties;
    }

    @Override
    public WebClient getObject() {
        return WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .codecs(config -> config.defaultCodecs().maxInMemorySize(2 * 1024 * 1024)) // 2MB buffer
                .build();
    }

    @Override
    public Class<?> getObjectType() {
        return WebClient.class;
    }

    /**
     * Singleton – one shared WebClient instance for the entire application.
     * WebClient is thread-safe and designed to be reused.
     */
    @Override
    public boolean isSingleton() {
        return true;
    }
}
