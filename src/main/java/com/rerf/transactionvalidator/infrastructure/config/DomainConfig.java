package com.rerf.transactionvalidator.infrastructure.config;

import com.rerf.transactionvalidator.domain.service.FraudDetectionDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainConfig {

    @Bean
    public FraudDetectionDomainService fraudDetectionDomainService() {
        return new FraudDetectionDomainService();
    }
}
