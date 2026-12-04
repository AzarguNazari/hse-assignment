package com.hse.exchange.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "exchange-rate.api")
public record ExchangeRateProperties(
        String baseUrl,
        String key,
        String baseCurrency
) {
}
