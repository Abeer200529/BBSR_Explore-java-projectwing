package com.bbsrexplore.dto;

public record ProfileResponse(
        Long userId,
        String username,
        String email,
        String fullName,
        String role,
        boolean active) {
}