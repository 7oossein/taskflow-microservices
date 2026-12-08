package com.taskflow.authservice.dto;

public record UtilisateurResponse(
        Long id,
        String username,
        String email,
        String role
) {
}