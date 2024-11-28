package com.home.latokenaibot.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.ai.document.Document;

import java.util.List;
import java.util.Optional;

public interface DataService {

    void load() throws JsonProcessingException;

    List<Document> searchData(String query);
}
