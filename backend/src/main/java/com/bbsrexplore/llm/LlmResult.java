package com.bbsrexplore.llm;

public record LlmResult(
        String reply,
        boolean fallback,
        String fallbackReason,
        String model,
        int promptTokens,
        int completionTokens
) {
    public static LlmResult ok(String reply, String model, int promptTokens, int completionTokens) {
        return new LlmResult(reply, false, null, model, promptTokens, completionTokens);
    }

    public static LlmResult fallback(String reply, String reason, String model) {
        return new LlmResult(reply, true, reason, model, 0, 0);
    }
}
