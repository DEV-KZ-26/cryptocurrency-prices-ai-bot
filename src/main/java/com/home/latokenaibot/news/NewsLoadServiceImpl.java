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
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.util.List;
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

    private final WebClient webClient;
    private final VectorStoreService vectorStoreService;

    @Override
    public void load() {
        readNews(Optional.empty());
        log.debug("News data import job is done.");
    }

    private void readNews(Optional<String> page) {
        String pageStr = page.orElse("");
        String newsUrl = "/api/pro/v1/posts/?auth_token=" + token + "&currencies=BTC,ETH,MC,USDT,SOL,BNB,XPR,DOGE,USDC,ADA," +
                "STETH,AVAX,TRX,TON,XLM,WSTETH,SHIB,WBTC,DOT,LINK&regions=ru&approved=true" + pageStr;
        log.debug("Getting Cryptopanic posts by URL {}", server + newsUrl);

        NewsApiResponse resp = webClientCryptopanic.get()
                .uri(newsUrl)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(NewsApiResponse.class)
                .block();

        if (CollectionUtils.isEmpty(resp.getResults())) {

            return;
        }

        resp.getResults().forEach(r -> {
            String url = r.getSource().getUrl();
            String news;
            String published = "Новость. Дата публикации статьи: " + Utils.getDate(r.getPublishedAt()) + "\n";
            try {
                news = getNewsByUrlJsoup(url);
                if (news != null) {
                    String text = published + news;
                    log.debug("News text {}", text.substring(0, 500));
                    vectorStoreService.addText(text);
                }
            } catch (IOException e) {
                log.error(e);
            }
        });

        if (resp.getNext() != null) {
            Utils.getParamFromUrl(resp.getNext(), "page").ifPresent(p -> readNews(Optional.of("&page=" + p)));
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
        String resp = webClient.get()
                .uri(url)
                .exchangeToMono(clientResponse -> {
                    if (clientResponse.statusCode().is3xxRedirection()) {
                        List<String> headers = clientResponse.headers().header(HttpHeaders.LOCATION);
                        log.debug("Location header size {}", headers.size());
                        log.debug("Header {}", headers);
                    }
                    return clientResponse.bodyToMono(String.class);
                })
                .block();
        org.jsoup.nodes.Document doc = Jsoup.parse(resp);
        String newsText = doc.body().text();
        log.debug("News text: {}", newsText);
        return newsText;
    }
}
