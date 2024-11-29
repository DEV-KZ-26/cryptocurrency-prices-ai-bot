package com.home.latokenaibot.chat;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.home.latokenaibot.DataLoadService;
import com.home.latokenaibot.chat.model.ChatMessage;
import com.home.latokenaibot.chat.model.ChatResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.*;

import static com.home.latokenaibot.config.AppConfig.CONTENT_TYPE;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/v1", produces = CONTENT_TYPE)
@Log4j2
public class ChatController {

    private final ChatService chatService;

    @Qualifier("newsLoader")
    private final DataLoadService newsLoader;

    @Qualifier("priceLoader")
    private final DataLoadService priceLoader;

    @GetMapping("/data/load/news")
    @Async
    public void loadNews() throws JsonProcessingException {
        newsLoader.load();
    }

    @GetMapping("/data/load/prices")
    @Async
    public void loadPrices() throws JsonProcessingException {
        priceLoader.load();
        log.debug("Prices import job is finished.");
    }

    @PostMapping("/chat/send")
    public ChatResponse sendMessage(@RequestBody ChatMessage chatMessage) {
        String response = chatService.chat(chatMessage.getMessage());
        return ChatResponse.builder()
                .response(response)
                .build();
    }
}
