package com.taskflow.authservice.controller;

import com.taskflow.authservice.dto.*;
import com.taskflow.authservice.entity.Utilisateur;
import com.taskflow.authservice.service.UtilisateurService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<?> register(@RequestBody Utilisateur request) {

        var utilisateur = utilisateurService.inscrire(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(utilisateur);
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
    @PutMapping("/me/username")
    public LoginResponse modifierMonUsername(
            @RequestBody String nouveauUsername
    ) {
        String token = utilisateurService.modifierMonUsername(nouveauUsername);

        return new LoginResponse(token, "Bearer");
    }
    @PutMapping("/me/password")
    public ResponseEntity<Void> modifierMonMotDePasse(
            @RequestBody ModifierMotDePasseRequest request
    ) {
        utilisateurService.modifierMonMotDePasse(
                request.ancienMotDePasse(),
                request.nouveauMotDePasse()
        );
        return ResponseEntity.noContent().build();
    }
}