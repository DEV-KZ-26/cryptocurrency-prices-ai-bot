package com.home.latokenaibot.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.home.latokenaibot.model.ChatMessage;
import com.home.latokenaibot.model.ChatResponse;
import com.home.latokenaibot.service.ChatService;
import com.home.latokenaibot.service.DataService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import static com.home.latokenaibot.config.AppConfig.CONTENT_TYPE;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/v1", produces = CONTENT_TYPE)
public class ChatController {

    private final ChatService chatService;
    private final DataService dataService;

    @GetMapping("/load-data")
    public void loadData() throws JsonProcessingException {
        dataService.load();
    }

    @PostMapping("/send")
    public ChatResponse sendMessage(@RequestBody ChatMessage chatMessage) {
        String response = chatService.chat(chatMessage.getMessage());
        return ChatResponse.builder()
                .response(response)
                .build();
    }
}
