package com.home.latokenaibot;

import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Date;
import java.util.Locale;
import java.util.Optional;

public class Utils {

    private static final String CURRENT_KZ_ZONE_ID = "GMT+05:00";
    private static ZoneId KZ = ZoneId.of(CURRENT_KZ_ZONE_ID);

    public static Optional<String> getParamFromUrl(String url, String param) {
        UriComponents uri = UriComponentsBuilder.fromUriString(url).build();

        if (uri.getQueryParams().containsKey(param)) {
            return Optional.of(uri.getQueryParams().get(param).get(0));
        }

        return Optional.empty();
    }

    public static String getHostFromUrl(String url) {
        UriComponents uri = UriComponentsBuilder.fromUriString(url).build();
        return uri.getHost();
    }

    /**
     * UTC format expecting "2024-11-28T11:19:09Z";
     *
     * @param dateStr
     * @return
     */
    public static String getDate(String dateStr) {
        return Instant.parse(dateStr)
                .atZone(ZoneId.of("Asia/Almaty"))
                .format(
                        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.LONG).withLocale(new Locale("ru")
                        ));
    }

    public static String getDate(Date date) {
        return date.toInstant()
                .atZone(ZoneId.of("Asia/Almaty"))
                .format(
                        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.LONG).withLocale(new Locale("ru")
                        ));
    }

    private static LocalDateTime convertToDate(Date dateToConvert) {
        return dateToConvert.toInstant().atZone(KZ).toLocalDateTime();
    }
}
