package com.taskflow.taskservice.controller;

import com.taskflow.taskservice.entity.Tache;
import com.taskflow.taskservice.service.TacheService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/taches")
public class TacheController {

    private final TacheService tacheService;
    private boolean estAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );
    }
    public TacheController(TacheService tacheService) {
        this.tacheService = tacheService;
    }
    @GetMapping
    public List<Tache> afficherTaches(Authentication authentication) {

        String username = authentication.getName();

        return tacheService.afficherTaches(username);
    }
    @PostMapping
    public ResponseEntity<Tache> creerTache(
            @RequestBody Tache tache,
            Authentication authentication
    ) {
        String username = authentication.getName();

        Tache nouvelleTache = tacheService.creerTache(tache, username);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(nouvelleTache);
    }
    @GetMapping("/{id}")
    public Tache trouverTache(
            @PathVariable Long id,
            Authentication authentication
    ) {

        String username = authentication.getName();
        boolean isAdmin = estAdmin(authentication);
        return tacheService.trouverTache(id, username, isAdmin);
    }
    @PutMapping("/{id}")
    public Tache modifierTache(
            @PathVariable Long id,
            @RequestBody Tache nouvellesDonnees,
            Authentication authentication
    ) {

        String username = authentication.getName();
        boolean isAdmin = estAdmin(authentication);
        return tacheService.modifierTache(id, nouvellesDonnees, username, isAdmin);
    }
    @DeleteMapping("/{id}")
    public String supprimerTache(
            @PathVariable Long id,
            Authentication authentication
    ) {

        String username = authentication.getName();
        boolean isAdmin = estAdmin(authentication);
        tacheService.supprimerTache(id, username, isAdmin);

        return "Tâche supprimée avec succès.";
    }
    @DeleteMapping("/utilisateur/{username}")
    public ResponseEntity<Void> supprimerToutesLesTaches(
            @PathVariable String username
    ) {
        tacheService.supprimerToutesLesTaches(username);

        return ResponseEntity.noContent().build();
    }
    @PatchMapping("/utilisateur/{ancienUsername}/username")
    public ResponseEntity<Void> modifierUsername(
            @PathVariable String ancienUsername,
            @RequestBody String nouveauUsername
    ) {
        tacheService.modifierUsername(ancienUsername, nouveauUsername);

        return ResponseEntity.noContent().build();
    }
    @PatchMapping("/{id}/terminer")
    public Tache terminerTache(
            @PathVariable Long id,
            Authentication authentication
    ) {

        String username = authentication.getName();
        boolean isAdmin = estAdmin(authentication);
        return tacheService.terminerTache(id, username, isAdmin);
    }
    @PatchMapping("/{id}/reactiver")
    public Tache reactiverTache(
            @PathVariable Long id,
            Authentication authentication
    ) {

        String username = authentication.getName();
        boolean isAdmin = estAdmin(authentication);
        return tacheService.reactiverTache(id, username, isAdmin);
    }
    @GetMapping("/admin")
    public List<Tache> afficherToutesLesTaches() {
        return tacheService.afficherToutesLesTaches();
    }
    @GetMapping("/admin/utilisateur/{username}")
    public List<Tache> afficherTachesUtilisateur(
            @PathVariable String username
    ) {
        return tacheService.afficherTachesUtilisateur(username);
    }
}