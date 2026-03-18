package dev.rest.controller;

public record AuthResponse(
        Long userId,
        String username,
        String message
) {}
