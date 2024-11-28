package com.home.latokenaibot.service;

import com.home.latokenaibot.model.crypropanic.CryptopanicApiPostsResponse;
import com.home.latokenaibot.util.Utils;
import groovy.util.logging.Log4j2;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.jsoup.Jsoup;
import org.jsoup.select.Elements;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.JsonReader;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@lombok.extern.log4j.Log4j2
@Service
@RequiredArgsConstructor
@Log4j2
public class DataServiceImpl implements DataService {

    @Value("${cryptopanic.server}")
    private String server;

    @Value("${cryptopanic.key}")
    private String token;

    @Value("${jsoup.timeout}")
    private int timeout;

    private final VectorStore vectorStore;

    @Qualifier("webClientCryptopanic")
    private final WebClient webClientCryptopanic;

    private final WebClient webClient;

    // private final ObjectMapper objectMapper;

    @Override
    public void load() {
        loadAsync();
    }

    @Override
    public List<Document> searchData(String query) {
        return vectorStore.similaritySearch(query);
    }

    @Async
    private void loadAsync() {
        readNews(Optional.empty());
    }

    private void readNews(Optional<String> page) {
        String pageStr = page.orElse("");
        String newsUrl = "/api/pro/v1/posts/?auth_token=" + token + "&currencies=BTC,ETH,MC,USDT,SOL,BNB,XPR,DOGE,USDC,ADA," +
                "STETH,AVAX,TRX,TON,XLM,WSTETH,SHIB,WBTC,DOT,LINK&regions=ru&approved=true" + pageStr;
        log.debug("Getting Cryptopanic posts by URL {}", server + newsUrl);

        CryptopanicApiPostsResponse resp = webClientCryptopanic.get()
                .uri(newsUrl)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(CryptopanicApiPostsResponse.class)
                .block();

        /*String jsonStr = objectMapper.writeValueAsString(resp);
        log.debug("Cryptopanic response: {}", jsonStr);*/

        if (CollectionUtils.isEmpty(resp.getResults())) {

            return;
        }

        resp.getResults().forEach(r -> {
            String url = r.getSource().getUrl();
            String news;
            String published = "Дата публикации статьи: " + r.getPublishedAt() + "\n\n";
            try {
                news = getNewsByUrlJsoup(url);
                if (news != null) {
                    log.debug("Processing external currency news by URL {}", url);
                    addTextToVertexStore(published + news);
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
        org.jsoup.nodes.Document doc = Jsoup.connect(url)
                .followRedirects(true)
                .userAgent("Mozilla")
                .timeout(timeout)
                .get();
        Elements elements = doc.getAllElements();
        return elements.text();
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
