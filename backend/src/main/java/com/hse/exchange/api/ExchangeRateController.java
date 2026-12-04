package com.hse.exchange.api;

import com.hse.exchange.service.ExchangeRateService;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ExchangeRateController implements ExchangeRateApi {

    private final ExchangeRateService exchangeRateService;

    ExchangeRateController(ExchangeRateService exchangeRateService) {
        this.exchangeRateService = exchangeRateService;
    }

    @Override
    public ExchangeRate latestRates(String base) {
        return exchangeRateService.getLatestRates(base);
    }

    @Override
    public CurrencyConversion convert(String from, String to, BigDecimal amount) {
        return exchangeRateService.convert(from, to, amount);
    }
}
