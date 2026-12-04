package com.hse.exchange.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.Map;
import lombok.Builder;

@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record ExchangeRateResponse(
        String result,
        @JsonProperty("error-type")
        String errorType,
        @JsonProperty("time_last_update_utc")
        String timeLastUpdateUtc,
        @JsonProperty("time_next_update_utc")
        String timeNextUpdateUtc,
        @JsonProperty("base_code")
        String baseCode,
        @JsonProperty("conversion_rates")
        Map<String, BigDecimal> conversionRates
) {
}
