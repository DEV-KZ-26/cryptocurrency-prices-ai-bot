package com.home.latokenaibot.store;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.JsonReader;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VectorStoreService {

    private final VectorStore vectorStore;

    public void addText(String data) {
        Optional.of(data).ifPresent(d -> {
            TextReader textReader = new TextReader(new ByteArrayResource(data.getBytes()));
            TokenTextSplitter tokenTextSplitter = new TokenTextSplitter();
            this.vectorStore.accept(tokenTextSplitter.apply(textReader.get()));
        });
    }

    public void addDocument(String data) {
        Optional.of(data).ifPresent(d -> this.vectorStore.add(List.of(new Document(data))));
    }

    public void addJson(String data) {
        JsonReader jsonReader = new JsonReader(new ByteArrayResource(data.getBytes()));
        TokenTextSplitter tokenTextSplitter = new TokenTextSplitter();
        this.vectorStore.accept(tokenTextSplitter.apply(jsonReader.get()));
    }

    public List<Document> search(String query) {
        return vectorStore.similaritySearch(query);
    }
}
