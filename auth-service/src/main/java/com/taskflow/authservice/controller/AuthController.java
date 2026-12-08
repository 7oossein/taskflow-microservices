package com.taskflow.authservice.controller;

import com.taskflow.authservice.dto.LoginRequest;
import com.taskflow.authservice.dto.LoginResponse;
import com.taskflow.authservice.dto.UtilisateurResponse;
import com.taskflow.authservice.entity.Utilisateur;
import com.taskflow.authservice.service.UtilisateurService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UtilisateurService utilisateurService;

    public AuthController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }
    @PostMapping("/register")
    public UtilisateurResponse inscrire(@RequestBody Utilisateur utilisateur) {

        Utilisateur nouveauUtilisateur = utilisateurService.inscrire(utilisateur);

        return new UtilisateurResponse(
                nouveauUtilisateur.getId(),
                nouveauUtilisateur.getUsername(),
                nouveauUtilisateur.getEmail(),
                nouveauUtilisateur.getRole()
        );
    }
    @PostMapping("/login")
    public LoginResponse connecter(@RequestBody LoginRequest request) {

        String token = utilisateurService.connecter(
                request.username(),
                request.password()
        );

        return new LoginResponse(token, "Bearer");
    }
    @GetMapping("/me")
    public String afficherUtilisateurConnecte(Authentication authentication) {
        return "Utilisateur connecté : " + authentication.getName();
    }
}