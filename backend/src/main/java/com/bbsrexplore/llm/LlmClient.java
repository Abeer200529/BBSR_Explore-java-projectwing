package com.bbsrexplore.llm;

public interface LlmClient {
    LlmResult generateReply(String userMessage);
}
