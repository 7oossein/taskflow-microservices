package com.taskflow.authservice.dto;

import com.taskflow.authservice.entity.Utilisateur;

public record UtilisateurAdminResponse(
        Long id,
        String username,
        String email,
        String role
) {
    public static UtilisateurAdminResponse depuis(Utilisateur utilisateur) {
        return new UtilisateurAdminResponse(
                utilisateur.getId(),
                utilisateur.getUsername(),
                utilisateur.getEmail(),
                utilisateur.getRole()
        );
    }
}