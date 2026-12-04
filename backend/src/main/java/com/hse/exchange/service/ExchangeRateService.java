package com.hse.exchange.service;

import com.hse.exception.ResourceNotFoundException;
import com.hse.exchange.api.CurrencyConversion;
import com.hse.exchange.api.ExchangeRate;
import com.hse.exchange.client.ExchangeRateClient;
import com.hse.exchange.client.ExchangeRateResponse;
import com.hse.exchange.config.ExchangeRateProperties;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Objects;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ExchangeRateService {

    private final ExchangeRateClient exchangeRateClient;
    private final ExchangeRateProperties properties;

    public ExchangeRateService(ExchangeRateClient exchangeRateClient, ExchangeRateProperties properties) {
        this.exchangeRateClient = exchangeRateClient;
        this.properties = properties;
    }

    @Cacheable(cacheNames = "exchangeRates", key = "#baseCurrency", unless = "#result == null")
    public ExchangeRate getLatestRates(String baseCurrency) {
        Objects.requireNonNull(baseCurrency, "base currency must not be null");
        ExchangeRateResponse response = exchangeRateClient.getLatestRates(properties.key(), baseCurrency);
        return ExchangeRate.builder()
                .baseCurrency(baseCurrency)
                .lastUpdatedUtc(response.timeLastUpdateUtc())
                .nextUpdatedUtc(response.timeNextUpdateUtc())
                .rates(Map.copyOf(response.conversionRates()))
                .build();
    }

    public CurrencyConversion convert(String fromCurrency, String toCurrency, BigDecimal amount) {
        Objects.requireNonNull(fromCurrency, "From currency should not be null");
        Objects.requireNonNull(toCurrency, "To currency must not be null");
        Objects.requireNonNull(amount, "The amount to convert must not be null");
        
        ExchangeRate latest = getLatestRates(fromCurrency);
        BigDecimal rate = latest.rates().get(toCurrency);
        if (rate == null) {
            LOGGER.warn("Unsupported target currency: {} (base={})", toCurrency, latest.baseCurrency());
            throw new ResourceNotFoundException("Unsupported target currency: " + toCurrency);
        }

        BigDecimal converted = amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        return CurrencyConversion.builder()
                .from(latest.baseCurrency())
                .to(toCurrency)
                .rate(rate)
                .amount(amount)
                .convertedAmount(converted)
                .build();
    }
}
