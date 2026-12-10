package com.taskflow.authservice.dto;

public record ModifierMotDePasseRequest(
        String ancienMotDePasse,
        String nouveauMotDePasse
) {
}