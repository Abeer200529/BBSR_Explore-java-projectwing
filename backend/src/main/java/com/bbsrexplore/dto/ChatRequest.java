package com.bbsrexplore.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @NotBlank(message = "Message must not be blank")
        @Size(max = 1000, message = "Message must be at most 1000 characters")
        String message
) {}
