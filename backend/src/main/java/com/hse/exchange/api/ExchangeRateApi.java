package com.hse.exchange.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * HTTP contract for the exchange-rate endpoints.
 *
 * <p>All routing and OpenAPI documentation lives here so the controller can stay focused on
 * delegating to the service layer.</p>
 */
@RequestMapping("/api/exchange-rates")
@Tag(name = "Exchange Rates", description = "Fetch the latest exchange rates and convert amounts between currencies.")
public interface ExchangeRateApi {

    @GetMapping
    @Operation(
            summary = "Get the latest exchange rates",
            description = "Fetches the latest exchange rates from the upstream provider, expressed relative to the requested base currency."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Exchange rates returned successfully",
                    content = @Content(schema = @Schema(implementation = ExchangeRate.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "The upstream exchange-rate provider could not be queried",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    ExchangeRate latestRates(
            @Parameter(
                    description = "Base currency for the returned rates. Defaults to the configured base currency (EUR) when omitted.",
                    example = "EUR"
            )
            @RequestParam String base
    );

    @GetMapping("/convert")
    @Operation(
            summary = "Convert an amount between currencies",
            description = "Converts an amount from one currency to another using the latest available exchange rate."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Amount converted successfully",
                    content = @Content(schema = @Schema(implementation = CurrencyConversion.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "The target currency is missing or the amount is negative",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "The target currency is not supported",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "The upstream exchange-rate provider could not be queried",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    CurrencyConversion convert(
            @Parameter(
                    description = "Source currency. Defaults to the configured base currency (EUR) when omitted.",
                    example = "EUR"
            )
            @RequestParam String from,
            @Parameter(description = "Target currency code", example = "USD", required = true)
            @RequestParam String to,
            @Parameter(description = "Amount to convert; must be zero or positive", example = "100.00", required = true)
            @RequestParam BigDecimal amount
    );
}
