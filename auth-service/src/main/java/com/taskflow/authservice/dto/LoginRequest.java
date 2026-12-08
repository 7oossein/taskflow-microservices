package com.taskflow.authservice.dto;

public record LoginRequest(
        String username,
        String password
) {
}