package com.home.latokenaibot.prices.model;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
public class CoinPriceChangeDetails {
    private Date priceChangeDate;
    private BigDecimal price;
}
