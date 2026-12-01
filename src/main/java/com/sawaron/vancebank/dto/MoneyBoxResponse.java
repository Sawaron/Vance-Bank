package com.sawaron.vancebank.dto;

import java.math.BigDecimal;

public record MoneyBoxResponse(Long id,
                               String name,
                               String description,
                               BigDecimal goal,
                               BigDecimal balance) {


}
