package com.home.latokenaibot.prices.model;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class Price {
    private Long dateMills;
    private BigDecimal price;
}
