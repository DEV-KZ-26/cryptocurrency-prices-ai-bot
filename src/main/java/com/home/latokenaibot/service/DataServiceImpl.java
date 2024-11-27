package com.home.latokenaibot.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.home.latokenaibot.model.crypropanic.CryptopanicApiPostsResponse;
import groovy.util.logging.Log4j2;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.JsonReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@lombok.extern.log4j.Log4j2
@Service
@RequiredArgsConstructor
@Log4j2
public class DataServiceImpl implements InitializingBean, DataService {

    @Value("${cryptopanic.server}")
    private String server;

    @Value("${cryptopanic.key}")
    private String token;

    private final VectorStore vectorStore;
    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    @Override
    public void load() throws JsonProcessingException {
        JsonReader jsonReader = new JsonReader(getData());
        TokenTextSplitter tokenTextSplitter = new TokenTextSplitter();
        this.vectorStore.accept(tokenTextSplitter.apply(jsonReader.get()));
    }

    @Override
    public List<Document> searchData(String query) {
        return vectorStore.similaritySearch(query);
    }

    private Resource getData() throws JsonProcessingException {
        CryptopanicApiPostsResponse resp = webClient.get()
                .uri("/api/v1/posts/?auth_token=" + token + "&public=true")
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(CryptopanicApiPostsResponse.class)
                .block();
        String jsonStr = objectMapper.writeValueAsString(resp);
        log.debug("Cryptopanic response: {}", jsonStr);
        return new ByteArrayResource(jsonStr.getBytes());
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        // load();
    }
}
