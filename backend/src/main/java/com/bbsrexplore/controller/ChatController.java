package com.bbsrexplore.controller;

import com.bbsrexplore.dto.ApiResponse;
import com.bbsrexplore.dto.ChatRequest;
import com.bbsrexplore.dto.ChatResponse;
import com.bbsrexplore.exception.RateLimitExceededException;
import com.bbsrexplore.llm.ChatRateLimiter;
import com.bbsrexplore.service.ChatService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/chat")
public class ChatController {

    private final ChatService chatService;
    private final ChatRateLimiter rateLimiter;

    public ChatController(ChatService chatService, ChatRateLimiter rateLimiter) {
        this.chatService = chatService;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ChatResponse>> chat(
            @Valid @RequestBody ChatRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest) {

        String clientKey = (authentication != null && authentication.getName() != null)
                ? "user:" + authentication.getName()
                : "ip:" + httpRequest.getRemoteAddr();

        if (!rateLimiter.tryAcquire(clientKey)) {
            throw new RateLimitExceededException("Too many chat requests. Please wait a minute and try again.");
        }

        ChatResponse response = chatService.ask(request.message());
        return ResponseEntity.ok(new ApiResponse<>(true, "Chat response generated", response));
    }
}
