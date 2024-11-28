package com.home.latokenaibot.chat;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.home.latokenaibot.chat.model.ChatMessage;
import com.home.latokenaibot.chat.model.ChatResponse;
import com.home.latokenaibot.DataLoadService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.*;

import static com.home.latokenaibot.config.AppConfig.CONTENT_TYPE;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/v1", produces = CONTENT_TYPE)
public class ChatController {

    private final ChatService chatService;
    private final DataLoadService dataLoadService;

    @GetMapping("/data/load")
    @Async
    public void loadData() throws JsonProcessingException {
        dataLoadService.load();
    }

    @PostMapping("/chat/send")
    public ChatResponse sendMessage(@RequestBody ChatMessage chatMessage) {
        String response = chatService.chat(chatMessage.getMessage());
        return ChatResponse.builder()
                .response(response)
                .build();
    }
}
