package com.sawaron.vancebank.dto;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record CreateAccountRequest(
        @NotNull Long userId,
        @PositiveOrZero BigDecimal initialBalance
) {}