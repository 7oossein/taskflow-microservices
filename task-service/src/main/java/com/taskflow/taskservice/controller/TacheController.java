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

        return tacheService.trouverTache(id, username);
    }
    @PutMapping("/{id}")
    public Tache modifierTache(
            @PathVariable Long id,
            @RequestBody Tache nouvellesDonnees,
            Authentication authentication
    ) {

        String username = authentication.getName();

        return tacheService.modifierTache(id, nouvellesDonnees, username);
    }
    @DeleteMapping("/{id}")
    public String supprimerTache(
            @PathVariable Long id,
            Authentication authentication
    ) {

        String username = authentication.getName();

        tacheService.supprimerTache(id, username);

        return "Tâche supprimée avec succès.";
    }
    @PatchMapping("/{id}/terminer")
    public Tache terminerTache(
            @PathVariable Long id,
            Authentication authentication
    ) {

        String username = authentication.getName();

        return tacheService.terminerTache(id, username);
    }
    @PatchMapping("/{id}/reactiver")
    public Tache reactiverTache(
            @PathVariable Long id,
            Authentication authentication
    ) {

        String username = authentication.getName();

        return tacheService.reactiverTache(id, username);
    }
}