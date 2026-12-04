package com.hse.exchange.api;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Builder;

@Builder
@Schema(name = "CurrencyConversion", description = "Result of converting an amount from one currency to another.")
public record CurrencyConversion(
        @Schema(description = "Source currency code", example = "EUR")
        String from,

        @Schema(description = "Target currency code", example = "USD")
        String to,

        @Schema(description = "Exchange rate applied to the source amount", example = "1.0877")
        BigDecimal rate,

        @Schema(description = "Original amount that was converted", example = "100.00")
        BigDecimal amount,

        @Schema(description = "Converted amount, rounded to two decimal places", example = "108.77")
        BigDecimal convertedAmount
) {
}
