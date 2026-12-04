package com.hse.exchange.client;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface ExchangeRateClient {

    @GetExchange("/{apiKey}/latest/{baseCurrency}")
    ExchangeRateResponse getLatestRates(@PathVariable String apiKey, @PathVariable String baseCurrency);
}
