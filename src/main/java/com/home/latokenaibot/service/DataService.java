package com.home.latokenaibot.service;

import org.springframework.ai.document.Document;

import java.util.List;

public interface DataService {

    void load();

    List<Document> searchData(String query);
}
