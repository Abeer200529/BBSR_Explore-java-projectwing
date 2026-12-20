package com.bbsrexplore.dto;

public record ChatResponse(
        String reply,
        boolean fallback,
        String fallbackReason,
        String model
) {}
