package com.home.latokenaibot.chat;

import com.home.latokenaibot.store.VectorStoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    @Qualifier("openAiChatModel")
    private final ChatModel chatClient;

    private final VectorStoreService vectorStoreService;

    private final String PROMPT_BLUEPRINT = """
              Ответьте на запрос, строго ссылаясь на предоставленный контекст:
              {context}
              Запрос:
              {query}
              Если у вас нет ответа из предоставленного контекста, просто скажите: 
              Извините, у меня нет информации, которую вы ищете.
            """;

    @Override
    public String chat(String query) {
        return chatClient.call(createPrompt(query, vectorStoreService.search(query)));
    }

    private String createPrompt(String query, List<Document> context) {
        PromptTemplate promptTemplate = new PromptTemplate(PROMPT_BLUEPRINT);
        promptTemplate.add("query", query);
        promptTemplate.add("context", context);
        return promptTemplate.render();
    }
}
