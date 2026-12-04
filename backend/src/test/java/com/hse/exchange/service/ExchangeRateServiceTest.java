package com.hse.exchange.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.hse.exception.ResourceNotFoundException;
import com.hse.exchange.api.CurrencyConversion;
import com.hse.exchange.api.ExchangeRate;
import com.hse.exchange.client.ExchangeRateClient;
import com.hse.exchange.client.ExchangeRateResponse;
import com.hse.exchange.config.ExchangeRateProperties;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ExchangeRateServiceTest {

    @Mock
    private ExchangeRateClient exchangeRateClient;

    private ExchangeRateService exchangeRateService;

    @BeforeEach
    void setUp() {
        ExchangeRateProperties properties =
                new ExchangeRateProperties("https://example.test/v6", "test-key", "EUR");
        exchangeRateService = new ExchangeRateService(exchangeRateClient, properties);
    }

    @Test
    void getLatestRatesUsesProvidedBaseCurrency() {
        when(exchangeRateClient.getLatestRates("test-key", "EUR")).thenReturn(successResponse());

        ExchangeRate response = exchangeRateService.getLatestRates("EUR");

        assertThat(response.baseCurrency()).isEqualTo("EUR");
        assertThat(response.rates()).containsEntry("USD", new BigDecimal("1.0877"));
    }

    @Test
    void convertRoundsConvertedAmountToTwoDecimals() {
        when(exchangeRateClient.getLatestRates("test-key", "EUR"))
                .thenReturn(responseWithRates(Map.of("EUR", BigDecimal.ONE, "USD", new BigDecimal("1.2345"))));

        CurrencyConversion response =
                exchangeRateService.convert("EUR", "USD", new BigDecimal("10"));

        assertThat(response.from()).isEqualTo("EUR");
        assertThat(response.to()).isEqualTo("USD");
        assertThat(response.convertedAmount()).isEqualByComparingTo("12.35");
    }

    @Test
    void convertRejectsUnsupportedTargetCurrency() {
        when(exchangeRateClient.getLatestRates("test-key", "EUR"))
                .thenReturn(responseWithRates(Map.of("EUR", BigDecimal.ONE)));

        assertThatThrownBy(() -> exchangeRateService.convert("EUR", "XYZ", BigDecimal.TEN))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private static ExchangeRateResponse successResponse() {
        return responseWithRates(Map.of("EUR", BigDecimal.ONE, "USD", new BigDecimal("1.0877")));
    }

    private static ExchangeRateResponse responseWithRates(Map<String, BigDecimal> rates) {
        return ExchangeRateResponse.builder()
                .result("success")
                .baseCode("EUR")
                .timeLastUpdateUtc("Wed, 02 Dec 2026 00:00:01 +0000")
                .timeNextUpdateUtc("Thu, 03 Dec 2026 00:00:01 +0000")
                .conversionRates(rates)
                .build();
    }
}
