package com.taskflow.authservice.controller;

import com.taskflow.authservice.dto.UtilisateurAdminResponse;
import com.taskflow.authservice.service.UtilisateurService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/utilisateurs")
public class AdminController {

    private final UtilisateurService utilisateurService;

    public AdminController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    // Afficher tous les utilisateurs
    @GetMapping
    public List<UtilisateurAdminResponse> afficherTous() {
        return utilisateurService.afficherTousLesUtilisateurs();
    }

    // Trouver un utilisateur par ID
    @GetMapping("/{id}")
    public UtilisateurAdminResponse trouver(@PathVariable Long id) {
        return utilisateurService.trouverUtilisateur(id);
    }

    // Modifier le rôle
    @PatchMapping("/{id}/role")
    public UtilisateurAdminResponse modifierRole(
            @PathVariable Long id,
            @RequestBody String nouveauRole
    ) {
        return utilisateurService.modifierRole(id, nouveauRole);
    }

    // Modifier le username
    @PutMapping("/{id}/username")
    public UtilisateurAdminResponse modifierUsername(
            @PathVariable Long id,
            @RequestBody String nouveauUsername
    ) {
        return utilisateurService.modifierUsername(id, nouveauUsername);
    }

    // Supprimer un utilisateur
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        utilisateurService.supprimerUtilisateur(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<Void> modifierMotDePasse(
            @PathVariable Long id,
            @RequestBody String nouveauMotDePasse
    ) {
        utilisateurService.modifierMotDePasse(id, nouveauMotDePasse);
        return ResponseEntity.noContent().build();
    }
}