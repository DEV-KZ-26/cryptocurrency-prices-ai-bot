package com.home.latokenaibot;

import com.home.latokenaibot.model.ChatMessage;
import com.home.latokenaibot.model.ChatResponse;
import com.home.latokenaibot.service.ChatService;
import com.home.latokenaibot.service.ChatServiceImpl;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClientException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    private ChatService chatService;

    @Mock
    private ChatClient.Builder chatClientBuilder;

    @Mock
    private ChatClient chatClientMock;

    @BeforeEach
    public void setup() {
        chatService = new ChatServiceImpl(chatClientBuilder);
        ReflectionTestUtils.setField(chatService, "chatClient", chatClientMock);
    }

    @Test
    public void testSendShouldThrowException() {
        String message = RandomStringUtils.randomAlphanumeric(3);
        String exceptionMessage = RandomStringUtils.randomAlphanumeric(3);
        ChatMessage chatMessage = ChatMessage.builder()
                .message(message)
                .build();

        when(chatClientMock.prompt(chatMessage.getMessage())).thenThrow(new RestClientException(exceptionMessage));

        assertThrows(RestClientException.class, () -> chatService.send(chatMessage));
        verify(chatClientMock, times(1)).prompt(chatMessage.getMessage());
    }

    @Test
    public void testSendShouldReturnAnswer() {
        String message = RandomStringUtils.randomAlphanumeric(3);
        String answer = RandomStringUtils.randomAlphanumeric(3);
        ChatMessage chatMessage = ChatMessage.builder()
                .message(message)
                .build();

        ChatClient.ChatClientRequestSpec mockChatClientRequestSpec = mock(ChatClient.ChatClientRequestSpec.class);
        ChatClient.CallResponseSpec mockCallResponseSpec = mock(ChatClient.CallResponseSpec.class);

        when(chatClientMock.prompt(chatMessage.getMessage())).thenReturn(mockChatClientRequestSpec);
        when(mockChatClientRequestSpec.call()).thenReturn(mockCallResponseSpec);
        when(mockCallResponseSpec.content()).thenReturn(answer);

        ChatResponse chatResponse = chatService.send(chatMessage);

        assertThat(chatResponse.getResponse()).isEqualTo(answer);
        verify(chatClientMock, times(1)).prompt(chatMessage.getMessage());
    }
}
