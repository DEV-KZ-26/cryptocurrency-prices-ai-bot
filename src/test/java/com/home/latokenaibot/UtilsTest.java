package com.home.latokenaibot;

import com.home.latokenaibot.util.Utils;
import lombok.extern.log4j.Log4j2;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Date;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

@Log4j2
public class UtilsTest {

    @Test
    void testExtractPage() {
        String urlStr = "https://cryptopanic.com/api/pro/v1/posts/?auth_token=7568&regions=ru&approved=true&page=2";

        assertThat(Utils.getParamFromUrl(urlStr, "page")).isPresent();
        assertThat(Utils.getParamFromUrl(urlStr, "page").get()).isEqualTo("2");
    }

    @Test
    void testGetDate() {
        String dateStr = "2024-11-28T11:19:09Z";
        String formattedDate = Instant.parse(dateStr)
                .atZone(ZoneId.of("Asia/Almaty"))
                .format(
                        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.LONG).withLocale(new Locale("ru")
                ));
        System.out.println("Date is: " + formattedDate);
    }
}
