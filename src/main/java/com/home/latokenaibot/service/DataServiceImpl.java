package com.home.latokenaibot.service;

import groovy.util.logging.Log4j2;
import groovy.util.logging.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.JsonReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@lombok.extern.log4j.Log4j2
@Service
@RequiredArgsConstructor
@Log4j2
public class DataServiceImpl implements InitializingBean, DataService {

    @Value("${cryptopanic.key}")
    private String token;

    @Value("${cryptopanic.server}")
    private String server;

    private final VectorStore vectorStore;

    @Override
    public void load() {
        JsonReader jsonReader = new JsonReader(getData());
        TokenTextSplitter tokenTextSplitter = new TokenTextSplitter();
        this.vectorStore.accept(tokenTextSplitter.apply(jsonReader.get()));
    }

    @Override
    public List<Document> searchData(String query) {
        return vectorStore.similaritySearch(query);
    }

    private Resource getData() {
        WebClient webClient = WebClient.builder()
                .baseUrl(server)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
        String resp = webClient.post()
                .uri("/api/v1/posts/?auth_token=" + token + "&public=true")
                .retrieve()
                .bodyToMono(String.class)
                .block();
        return new ByteArrayResource(resp.getBytes());
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        load();
    }
}
