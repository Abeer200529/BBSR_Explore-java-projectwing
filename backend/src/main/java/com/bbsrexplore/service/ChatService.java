package com.bbsrexplore.service;

import com.bbsrexplore.config.LlmProperties;
import com.bbsrexplore.dto.ChatResponse;
import com.bbsrexplore.llm.LlmClient;
import com.bbsrexplore.llm.LlmQuotaService;
import com.bbsrexplore.llm.LlmResult;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final LlmClient llmClient;
    private final LlmQuotaService quotaService;
    private final LlmProperties properties;

    public ChatService(LlmClient llmClient, LlmQuotaService quotaService, LlmProperties properties) {
        this.llmClient = llmClient;
        this.quotaService = quotaService;
        this.properties = properties;
    }

    public ChatResponse ask(String userMessage) {
        if (!quotaService.hasQuotaRemaining()) {
            return new ChatResponse(
                    "Daily AI usage quota has been reached. Please try again tomorrow.",
                    true,
                    "QUOTA_EXCEEDED",
                    properties.getModel());
        }

        LlmResult result = llmClient.generateReply(userMessage);
        int totalTokens = result.promptTokens() + result.completionTokens();
        if (totalTokens > 0) {
            quotaService.recordUsage(totalTokens);
        }

        return new ChatResponse(
                result.reply(),
                result.fallback(),
                result.fallbackReason(),
                result.model());
    }
}
