package com.bbsrexplore.llm;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bbsrexplore.config.LlmProperties;
import org.junit.jupiter.api.Test;

class ChatRateLimiterTest {

    @Test
    void tryAcquire_allowsUpToLimitThenBlocks() {
        LlmProperties properties = new LlmProperties();
        properties.setRateLimitPerMinute(2);
        ChatRateLimiter limiter = new ChatRateLimiter(properties);

        assertTrue(limiter.tryAcquire("user:alice"));
        assertTrue(limiter.tryAcquire("user:alice"));
        assertFalse(limiter.tryAcquire("user:alice"));
        assertTrue(limiter.tryAcquire("user:bob"));
    }
}
