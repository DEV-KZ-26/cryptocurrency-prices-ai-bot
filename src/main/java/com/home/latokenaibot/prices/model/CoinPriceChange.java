package com.home.latokenaibot.prices.model;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class CoinPriceChange {
    private String coinName;
    private String coinSymbol;
    private List<CoinPriceChangeDetails> coinPriceChangeDetails;
}
