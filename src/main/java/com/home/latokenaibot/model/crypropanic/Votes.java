
package com.home.latokenaibot.model.crypropanic;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Votes {
    private Integer negative;
    private Integer positive;
    private Integer important;
    private Integer liked;
    private Integer disliked;
    private Integer lol;
    private Integer toxic;
    private Integer saved;
    private Integer comments;
}
