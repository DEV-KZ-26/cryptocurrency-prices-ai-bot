package com.home.latokenaibot.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {

    private final VectorStore vectorStore;

    @Override
    public List<Document> search(String query) {
        return vectorStore.similaritySearch(query);
    }
}
