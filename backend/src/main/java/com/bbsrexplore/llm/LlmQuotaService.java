package com.bbsrexplore.llm;

import com.bbsrexplore.config.LlmProperties;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.stereotype.Service;

@Service
public class LlmQuotaService {

    private final LlmProperties properties;
    private final AtomicReference<LocalDate> currentDay = new AtomicReference<>(LocalDate.now());
    private final AtomicInteger tokensUsedToday = new AtomicInteger(0);

    public LlmQuotaService(LlmProperties properties) {
        this.properties = properties;
    }

    public boolean hasQuotaRemaining() {
        resetIfNewDay();
        return tokensUsedToday.get() < properties.getDailyTokenQuota();
    }

    public void recordUsage(int tokens) {
        resetIfNewDay();
        if (tokens > 0) {
            tokensUsedToday.addAndGet(tokens);
        }
    }

    public int getTokensUsedToday() {
        resetIfNewDay();
        return tokensUsedToday.get();
    }

    private void resetIfNewDay() {
        LocalDate today = LocalDate.now();
        LocalDate recorded = currentDay.get();
        if (!today.equals(recorded) && currentDay.compareAndSet(recorded, today)) {
            tokensUsedToday.set(0);
        }
    }
}
