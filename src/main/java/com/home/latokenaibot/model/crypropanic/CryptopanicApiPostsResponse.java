
package com.home.latokenaibot.model.crypropanic;

import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
public class CryptopanicApiPostsResponse {
    private Integer count;
    private String next;
    private Object previous;
    private List<Result> results = new ArrayList<Result>();
}
