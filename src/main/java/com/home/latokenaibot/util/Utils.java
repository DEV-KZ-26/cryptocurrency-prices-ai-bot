package com.home.latokenaibot.util;

import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Optional;

public class Utils {

    public static Optional<String> getParamFromUrl(String url, String param) {
        UriComponents uri = UriComponentsBuilder.fromUriString(url).build();

        if (uri.getQueryParams().containsKey(param)) {
            return Optional.of(uri.getQueryParams().get(param).get(0));
        }

        return Optional.empty();
    }
}
