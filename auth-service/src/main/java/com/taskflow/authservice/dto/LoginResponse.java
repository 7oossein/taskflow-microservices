package com.taskflow.authservice.dto;

public record LoginResponse(
        String token,
        String type
) {
}