package com.home.latokenaibot.service;

import org.springframework.ai.document.Document;

import java.util.List;

public interface SearchService {
    List<Document> search(String query);
}
