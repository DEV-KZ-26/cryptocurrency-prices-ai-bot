package com.home.latokenaibot;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

   /* private ChatService chatService;

    @Mock
    private ChatClient chatClientMock;

    @BeforeEach
    public void setup() {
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
    }*/
}
