
package com.home.latokenaibot.model.crypropanic;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Source {
    private String title;
    private String region;
    private String domain;
    private Object path;
    private String type;
    private String url;
}
