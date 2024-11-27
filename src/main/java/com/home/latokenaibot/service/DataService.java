package com.home.latokenaibot.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.ai.document.Document;

import java.util.List;

public interface DataService {

    void load() throws JsonProcessingException;

    List<Document> searchData(String query);
}
