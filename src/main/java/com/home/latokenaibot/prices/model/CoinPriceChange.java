package com.home.latokenaibot.prices.model;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
public class CoinPriceChange {
    private String coinName;
    private Date priceChangeDate;
    private BigDecimal price;
}
