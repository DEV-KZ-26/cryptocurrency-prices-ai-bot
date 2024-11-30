package com.home.latokenaibot.news;

import com.home.latokenaibot.DataLoadService;
import com.home.latokenaibot.Utils;
import com.home.latokenaibot.news.model.NewsApiResponse;
import com.home.latokenaibot.store.VectorStoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.collections4.CollectionUtils;
import org.jsoup.Jsoup;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.util.Optional;

@Service("newsLoader")
@RequiredArgsConstructor
@Log4j2
public class NewsLoadServiceImpl implements DataLoadService {

    @Value("${cryptopanic.server}")
    private String server;

    @Value("${cryptopanic.key}")
    private String token;

    @Value("${jsoup.timeout}")
    private int timeout;

    @Qualifier("webClientCryptopanic")
    private final WebClient webClientCryptopanic;

    @Value("${webclient.max-mem}")
    private int maxMem;

    private final WebClient webClient;

    private final VectorStoreService vectorStoreService;

    @Override
    public void load() {
        readNews(Optional.empty());
        log.debug("News data import job is done.");
    }

    private void readNews(Optional<String> page) {
        String pageStr = page.orElse("");
        String newsUrl = "/api/pro/v1/posts/?auth_token=" + token + "&currencies=BTC,ETH,MC,USDT,SOL,BNB,XRP,DOGE,USDC,ADA," +
                "STETH,AVAX,TRX,TON,XLM,WSTETH,SHIB,WBTC,DOT,LINK&regions=ru&approved=true" + pageStr;
        // String newsUrl = "/api/pro/v1/posts/?auth_token=" + token + "&regions=ru&approved=true" + pageStr;
        log.debug("Getting Cryptopanic posts by URL {}", server + newsUrl);

        NewsApiResponse newsApiResponse = webClientCryptopanic.get()
                .uri(newsUrl)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(NewsApiResponse.class)
                .block();

        if (CollectionUtils.isEmpty(newsApiResponse.getResults())) {

            return;
        }

        newsApiResponse.getResults().forEach(r -> {
            String url = r.getSource().getUrl();
            String news;
            String published = "Новость по изменениям цен криптовалют, прогнозы и аналитика. Дата публикации статьи: " + Utils.getDate(r.getPublishedAt()) + "\n";
            try {
                news = getNewsByUrlJsoup(url);
                if (news != null) {
                    String text = published + news;
                    log.debug("News text {}", text.length() > 500 ? text.substring(0, 500) : text);
                    vectorStoreService.addText(text);
                }
            } catch (IOException e) {
                log.error(e);
            }
        });

        if (newsApiResponse.getNext() != null) {
            Utils.getParamFromUrl(newsApiResponse.getNext(), "page").ifPresent(p -> readNews(Optional.of("&page=" + p)));
        }
    }

    private String getNewsByUrl(String url) {
        String resp = webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(String.class)
                .onErrorComplete()
                .block();
        log.debug("News by source UR {} response: {}", url, resp);
        return resp;
    }

    private String getNewsByUrlJsoup(String url) throws IOException {
        log.debug("Processing external currency news by URL {}", url);
        String resp;
        try {
            resp = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception e) {
            log.error("Can't reach URL {}, timeout", url);

            return null;
        }
        org.jsoup.nodes.Document doc = Jsoup.parse(resp);
        return doc.body().text();
    }
}
