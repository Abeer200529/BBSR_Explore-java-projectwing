package com.bbsrexplore.dto;

public record UserResponse(
        Long userId,
        String username,
        String email,
        String fullName,
        String role) {
}
