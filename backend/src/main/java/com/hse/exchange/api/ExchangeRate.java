package com.hse.exchange.api;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.Map;
import lombok.Builder;

@Builder
@Schema(name = "ExchangeRate", description = "Latest exchange rates relative to a base currency.")
public record ExchangeRate(
        @Schema(description = "Base currency the rates are expressed against", example = "EUR")
        String baseCurrency,

        @Schema(description = "Timestamp of the last upstream update (UTC)", example = "Wed, 02 Dec 2026 00:00:01 +0000")
        String lastUpdatedUtc,

        @Schema(description = "Timestamp of the next scheduled upstream update (UTC)", example = "Thu, 03 Dec 2026 00:00:01 +0000")
        String nextUpdatedUtc,

        @Schema(
                description = "Map of currency code to exchange rate relative to the base currency",
                example = "{\"EUR\": 1, \"USD\": 1.0877, \"GBP\": 0.8346}"
        )
        Map<String, BigDecimal> rates
) {
}
