package com.bbsrexplore.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bbsrexplore.config.LlmProperties;
import com.bbsrexplore.dto.ChatResponse;
import com.bbsrexplore.llm.LlmClient;
import com.bbsrexplore.llm.LlmQuotaService;
import com.bbsrexplore.llm.LlmResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    private LlmClient llmClient;

    private LlmProperties properties;
    private LlmQuotaService quotaService;
    private ChatService chatService;

    @BeforeEach
    void setUp() {
        properties = new LlmProperties();
        properties.setModel("gemini-2.5-flash");
        properties.setDailyTokenQuota(100);
        quotaService = new LlmQuotaService(properties);
        chatService = new ChatService(llmClient, quotaService, properties);
    }

    @Test
    void ask_returnsNormalReplyAndRecordsTokens() {
        when(llmClient.generateReply("Best cafes?"))
                .thenReturn(LlmResult.ok("Try Bocca Cafe in Master Canteen.", "gemini-2.5-flash", 10, 20));

        ChatResponse response = chatService.ask("Best cafes?");

        assertFalse(response.fallback());
        assertNull(response.fallbackReason());
        assertEquals("Try Bocca Cafe in Master Canteen.", response.reply());
        assertEquals(30, quotaService.getTokensUsedToday());
        verify(llmClient).generateReply("Best cafes?");
    }

    @Test
    void ask_returnsFallbackOnTimeout() {
        when(llmClient.generateReply(anyString()))
                .thenReturn(LlmResult.fallback("The AI assistant took too long to respond. Please try again.", "TIMEOUT", "gemini-2.5-flash"));

        ChatResponse response = chatService.ask("Plan a 1-day trip");

        assertTrue(response.fallback());
        assertEquals("TIMEOUT", response.fallbackReason());
    }

    @Test
    void ask_returnsControlledFallbackWhenDailyQuotaExceeded() {
        quotaService.recordUsage(100);

        ChatResponse response = chatService.ask("Hello");

        assertTrue(response.fallback());
        assertEquals("QUOTA_EXCEEDED", response.fallbackReason());
        verify(llmClient, never()).generateReply(anyString());
    }
}
