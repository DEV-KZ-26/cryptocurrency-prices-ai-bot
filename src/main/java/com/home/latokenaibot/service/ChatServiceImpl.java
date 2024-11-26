package com.home.latokenaibot.service;

import com.home.latokenaibot.model.ChatMessage;
import com.home.latokenaibot.model.ChatResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements InitializingBean, ChatService {

    @Qualifier("openAiChatModel")
    private final ChatModel chatClient;
    private final DataRetrievalService dataRetrievalService;

    private final String PROMPT_BLUEPRINT = """
              Answer the query strictly referring the provided context:
              {context}
              Query:
              {query}
              In case you don't have any answer from the context provided, just say:
              I'm sorry I don't have the information you are looking for.
            """;

    // private final ChatClient.Builder chatClientBuilder;
    //private ChatClient chatClient;

    @Override
    public void afterPropertiesSet() {
        // chatClient = chatClientBuilder.build();
    }

    public String chat(String query) {
        return chatClient.call(createPrompt(query, dataRetrievalService.searchData(query)));
    }

    private String createPrompt(String query, List<Document> context) {
        PromptTemplate promptTemplate = new PromptTemplate(PROMPT_BLUEPRINT);
        promptTemplate.add("query", query);
        promptTemplate.add("context", context);
        return promptTemplate.render();
    }

    @Override
    public ChatResponse send(ChatMessage chatMessage) {
      /*  String response = chatClient.prompt(chatMessage.getMessage())
                .call()
                .content();
        return ChatResponse.builder()
                .response(response)
                .build();*/
        return null;
    }
}
