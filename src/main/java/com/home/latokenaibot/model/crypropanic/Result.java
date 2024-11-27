
package com.home.latokenaibot.model.crypropanic;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
public class Result {
    private String kind;
    private String domain;
    private Source source;
    private String title;

    @JsonProperty("published_at")
    private String publishedAt;

    private String slug;
    private Integer id;
    private String url;

    @JsonProperty("created_at")
    private String createdAt;

    private Votes votes;
    private List<Currency> currencies = new ArrayList<Currency>();
}
