package com.bbsrexplore.llm;

import com.bbsrexplore.config.LlmProperties;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class ChatRateLimiter {

    private static final long WINDOW_SECONDS = 60L;

    private final LlmProperties properties;
    private final Map<String, Deque<Long>> requestLog = new ConcurrentHashMap<>();

    public ChatRateLimiter(LlmProperties properties) {
        this.properties = properties;
    }

    public boolean tryAcquire(String clientKey) {
        long now = Instant.now().getEpochSecond();
        long cutoff = now - WINDOW_SECONDS;
        int limit = Math.max(1, properties.getRateLimitPerMinute());

        Deque<Long> timestamps = requestLog.computeIfAbsent(clientKey, k -> new ArrayDeque<>());
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && timestamps.peekFirst() <= cutoff) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= limit) {
                return false;
            }
            timestamps.addLast(now);
            return true;
        }
    }
}
