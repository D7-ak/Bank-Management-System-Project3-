package com.example.project3.DTOIN;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransferDTOIN(
        @NotNull(message = "is required")
        Integer fromAccountId,
        @NotNull(message = "is required")
        Integer toAccountId,
        @NotNull(message = "is required")
        @Positive(message = "must be greater than zero")
        @Digits(integer = 12, fraction = 2, message = "must have at most 12 digits and 2 decimals")
        BigDecimal amount) {
}
