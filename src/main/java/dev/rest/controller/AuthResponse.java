package dev.rest.controller;

public record AuthResponse(
        Long userId,
        String username,
        String message,
        String token   // 로그인 시 발급, 회원가입 시 null
) {}
