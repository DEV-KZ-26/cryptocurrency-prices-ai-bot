
package com.home.latokenaibot.news.model;

import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
public class NewsApiResponse {
    private Integer count;
    private String next;
    private Object previous;
    private List<Result> results = new ArrayList<Result>();
}
