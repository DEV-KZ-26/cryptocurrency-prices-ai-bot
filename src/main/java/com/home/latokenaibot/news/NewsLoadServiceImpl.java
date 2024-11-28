package com.home.latokenaibot.news;

import com.home.latokenaibot.DataLoadService;
import com.home.latokenaibot.Utils;
import com.home.latokenaibot.news.model.NewsApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.springframework.ai.reader.JsonReader;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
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

    private final WebClient webClient;
    private final VectorStore vectorStore;

    // private final ObjectMapper objectMapper;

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

        /*String jsonStr = objectMapper.writeValueAsString(resp);
        log.debug("Cryptopanic response: {}", jsonStr);*/

        if (CollectionUtils.isEmpty(resp.getResults())) {

            return;
        }

        resp.getResults().forEach(r -> {
            String url = r.getSource().getUrl();
            String news;
            String published = "Дата публикации новости: " + Utils.getDate(r.getPublishedAt()) + "\n";
            try {
                news = getNewsByUrlJsoup(url);
                if (news != null) {
                    String text = published + news;
                    log.debug("News text {}", text.substring(0, 500));
                    addTextToVertexStore(text);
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
        String location = url;
        String previousLocation;
        try {
            int k = 0;
            do {
                previousLocation = location;
                if (!location.contains("https://")) {
                    String host = Utils.getHostFromUrl(previousLocation);
                    log.debug("New location {} without host, adding host {}", location, host);
                    location += host;
                }
                log.debug("Trying to reach web page by URL {}", location);
                Connection.Response response = Jsoup.connect(location).followRedirects(false).execute();
                location = response.header("location");
                log.debug("Found redirect URL {} for parent location {}", location, previousLocation);
                k++;
            } while (StringUtils.isNotEmpty(location) && !location.equals(previousLocation));

            location = previousLocation;

            log.debug("Last location {}", location);

            if (location != null) {
                org.jsoup.nodes.Document doc = Jsoup.connect(location)
                        //.followRedirects(true)
                        .userAgent("Mozilla")
                        .timeout(timeout)
                        .get();

                return doc.body().text();
            }

        } catch (java.net.SocketTimeoutException e) {
            log.error("Timeout URL {}", url);
        }

        return null;
    }

    private void addJsonToVertexStore(String data) {
        JsonReader jsonReader = new JsonReader(new ByteArrayResource(data.getBytes()));
        TokenTextSplitter tokenTextSplitter = new TokenTextSplitter();
        this.vectorStore.accept(tokenTextSplitter.apply(jsonReader.get()));
    }

    private void addTextToVertexStore(String data) {
        Optional.of(data).ifPresent(d -> {
            TextReader textReader = new TextReader(new ByteArrayResource(data.getBytes()));
            TokenTextSplitter tokenTextSplitter = new TokenTextSplitter();
            this.vectorStore.accept(tokenTextSplitter.apply(textReader.get()));
        });
    }
}
