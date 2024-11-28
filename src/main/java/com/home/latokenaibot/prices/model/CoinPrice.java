package com.home.latokenaibot.prices.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
public class CoinPrice {
    @JsonProperty("prices")
    private List<List<Long>> prices = new ArrayList<List<Long>>();
    @JsonProperty("market_caps")
    private List<List<Long>> marketCaps = new ArrayList<List<Long>>();
    @JsonProperty("total_volumes")
    private List<List<Long>> totalVolumes = new ArrayList<List<Long>>();
}
