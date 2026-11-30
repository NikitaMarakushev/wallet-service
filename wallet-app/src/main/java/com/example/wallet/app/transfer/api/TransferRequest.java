package com.example.wallet.app.transfer.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record TransferRequest(
        @NotNull @Schema(example = "70711ff3-b28b-48a1-9a79-1916338570ff") UUID sourceWalletId,
        @NotNull @Schema(example = "e82b9be7-21af-424e-84b7-f41c19320cfb") UUID destinationWalletId,
        @Min(1) @Schema(description = "Amount in minor units: 50000 = 500.00 RUB", example = "50000") Long amountMinor,
        @NotBlank @Schema(example = "RUB", allowableValues = {"RUB", "USD", "EUR"}) String currency
) {}
