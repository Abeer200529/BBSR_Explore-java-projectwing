package com.bbsrexplore.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.bbsrexplore.dto.ApiResponse;
import com.bbsrexplore.dto.ChatRequest;
import com.bbsrexplore.dto.ChatResponse;
import com.bbsrexplore.exception.RateLimitExceededException;
import com.bbsrexplore.llm.ChatRateLimiter;
import com.bbsrexplore.service.ChatService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
class ChatControllerTest {

    @Mock
    private ChatService chatService;

    @Mock
    private ChatRateLimiter rateLimiter;

    @InjectMocks
    private ChatController chatController;

    @Test
    void chat_returnsOkWhenWithinRateLimit() {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("alice@example.com");
        when(rateLimiter.tryAcquire("user:alice@example.com")).thenReturn(true);
        when(chatService.ask("Hi")).thenReturn(new ChatResponse("Hello!", false, null, "gemini-2.5-flash"));

        ResponseEntity<ApiResponse<ChatResponse>> response =
                chatController.chat(new ChatRequest("Hi"), auth, mock(HttpServletRequest.class));

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Hello!", response.getBody().getData().reply());
    }

    @Test
    void chat_throwsRateLimitExceededWhenBlocked() {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("alice@example.com");
        when(rateLimiter.tryAcquire("user:alice@example.com")).thenReturn(false);

        assertThrows(
                RateLimitExceededException.class,
                () -> chatController.chat(new ChatRequest("Hi"), auth, mock(HttpServletRequest.class))
        );
    }
}
