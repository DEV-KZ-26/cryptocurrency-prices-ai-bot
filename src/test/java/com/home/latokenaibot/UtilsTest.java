package com.home.latokenaibot;

import lombok.extern.log4j.Log4j2;
import org.junit.jupiter.api.Test;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import static org.assertj.core.api.Assertions.assertThat;

@Log4j2
public class UtilsTest {

    @Test
    void testExtractPage() {
        String urlStr = "https://cryptopanic.com/api/pro/v1/posts/?auth_token=75682374c1c776cc7f43d47c808413b11f94a0ee&" +
                "currencies=BTC%2CETH%2CMC%2CUSDT%2CSOL%2CBNB%2CXPR%2CDOGE%2CUSDC%2CADA%2CSTETH%2CAVAX%2CTRX%2CTON%2CXL" +
                "M%2CWSTETH%2CSHIB%2CWBTC%2CDOT%2CLINK&regions=ru&approved=true&page=2";

        UriComponents uri = UriComponentsBuilder.fromUriString(urlStr).build();
        log.info(uri.getQueryParams());

        assertThat(uri.getQueryParams().get("page").get(0)).isEqualTo("2");
    }
}
