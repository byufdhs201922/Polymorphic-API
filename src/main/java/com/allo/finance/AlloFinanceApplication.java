package com.allo.finance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class AlloFinanceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AlloFinanceApplication.class, args);
    }
}
