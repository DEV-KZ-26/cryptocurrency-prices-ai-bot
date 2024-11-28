
package com.home.latokenaibot.news.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Currency {
    private String code;
    private String title;
    private String slug;
    private String url;
}
