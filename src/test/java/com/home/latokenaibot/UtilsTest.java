package com.home.latokenaibot;

import com.home.latokenaibot.util.Utils;
import lombok.extern.log4j.Log4j2;
import org.junit.jupiter.api.Test;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import static org.assertj.core.api.Assertions.assertThat;

@Log4j2
public class UtilsTest {

    @Test
    void testExtractPage() {
        String urlStr = "https://cryptopanic.com/api/pro/v1/posts/?auth_token=7568&regions=ru&approved=true&page=2";

        assertThat(Utils.getParamFromUrl(urlStr, "page")).isPresent();
        assertThat(Utils.getParamFromUrl(urlStr, "page").get()).isEqualTo("2");
    }
}
