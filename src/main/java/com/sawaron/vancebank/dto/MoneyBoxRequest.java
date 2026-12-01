package com.sawaron.vancebank.dto;

import java.math.BigDecimal;

public record MoneyBoxRequest(String name,
                              BigDecimal goal,
                              String description) {
}