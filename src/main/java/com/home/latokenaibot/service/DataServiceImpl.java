package com.home.latokenaibot.service;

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
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class DataServiceImpl implements InitializingBean, DataService {

    @Value("${cryptopanic.key}")
    private String token;

    @Value("${cryptopanic.server}")
    private String server;

    private final VectorStore vectorStore;
    private final WebClient client;

    @Override
    public void load() {
        JsonReader jsonReader = new JsonReader(getData());
        var tokenTextSplitter = new TokenTextSplitter();
        this.vectorStore.accept(tokenTextSplitter.apply(jsonReader.get()));
    }

    @Override
    public List<Document> searchData(String query) {
        return vectorStore.similaritySearch(query);
    }

    private Resource getData() {
        String resp = client.post()
                .uri(server + "/api/v1/posts/?auth_token=" + token + "&public=true")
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
