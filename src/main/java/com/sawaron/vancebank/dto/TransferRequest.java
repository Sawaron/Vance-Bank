package com.sawaron.vancebank.dto;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransferRequest(@NotNull(message = "не может быть пустым")  Long fromId,@NotNull(message = "не может быть пустым")  Long toId,@NotNull(message = "не может быть пустым")  @Positive(message = "должен быть положительным") BigDecimal amount) {
}
