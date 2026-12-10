package com.taskflow.authservice.service;

import com.taskflow.authservice.client.TaskServiceClient;
import com.taskflow.authservice.dto.UtilisateurAdminResponse;
import com.taskflow.authservice.entity.Utilisateur;
import com.taskflow.authservice.exception.EmailDejaExistantException;
import com.taskflow.authservice.exception.InfosIncorrectesException;
import com.taskflow.authservice.exception.UsernameDejaExistantException;
import com.taskflow.authservice.exception.UtilisateurIntrouvableException;
import com.taskflow.authservice.repository.UtilisateurRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TaskServiceClient taskServiceClient;

    public UtilisateurService(
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            TaskServiceClient taskServiceClient
    ) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.taskServiceClient = taskServiceClient;
    }
    public Utilisateur inscrire(Utilisateur utilisateur) {

        if (utilisateurRepository.findByUsername(utilisateur.getUsername()).isPresent()) {
            throw new UsernameDejaExistantException("Ce username existe déjà.");
        }

        if (utilisateurRepository.findByEmail(utilisateur.getEmail()).isPresent()) {
            throw new EmailDejaExistantException("Cet email existe déjà.");
        }
        utilisateur.setPassword(
                passwordEncoder.encode(utilisateur.getPassword())
        );
        utilisateur.setRole("USER");
        return utilisateurRepository.save(utilisateur);
    }
    public String connecter(String username, String password) {

        Utilisateur utilisateur = utilisateurRepository.findByUsername(username)
                .orElseThrow(() ->
                        new InfosIncorrectesException("Username ou mot de passe incorrect(s).")
                );

        if (!passwordEncoder.matches(password, utilisateur.getPassword())) {
            throw new InfosIncorrectesException("Username ou mot de passe incorrect(s).");
        }

        return jwtService.genererToken(utilisateur);
    }
    // Afficher tous les utilisateurs
    public List<UtilisateurAdminResponse> afficherTousLesUtilisateurs() {
        return utilisateurRepository.findAll()
                .stream()
                .map(UtilisateurAdminResponse::depuis)
                .toList();
    }

    // Trouver un utilisateur par ID
    public UtilisateurAdminResponse trouverUtilisateur(Long id) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() ->
                        new UtilisateurIntrouvableException("Utilisateur introuvable.")
                );

        return UtilisateurAdminResponse.depuis(utilisateur);
    }

    public UtilisateurAdminResponse modifierRole(Long id, String nouveauRole) {

        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() ->
                        new UtilisateurIntrouvableException("Utilisateur introuvable.")
                );

        if (!nouveauRole.equals("USER") && !nouveauRole.equals("ADMIN")) {
            throw new IllegalArgumentException("Rôle invalide. Utilisez USER ou ADMIN.");
        }

        utilisateur.setRole(nouveauRole);

        Utilisateur utilisateurModifie = utilisateurRepository.save(utilisateur);

        return UtilisateurAdminResponse.depuis(utilisateurModifie);
    }

    public UtilisateurAdminResponse modifierUsername(
            Long id,
            String nouveauUsername
    ) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() ->
                        new UtilisateurIntrouvableException("Utilisateur introuvable.")
                );

        // Vérifier si le nouveau username appartient à un autre utilisateur
        utilisateurRepository.findByUsername(nouveauUsername)
                .filter(existant -> !existant.getId().equals(id))
                .ifPresent(existant -> {
                    throw new UsernameDejaExistantException(
                            "Ce username existe déjà."
                    );
                });

        String ancienUsername = utilisateur.getUsername();

        // Modifier le username des tâches dans Task Service
        taskServiceClient.modifierUsername(ancienUsername, nouveauUsername);

        // Modifier le username dans Auth Service
        utilisateur.setUsername(nouveauUsername);

        Utilisateur utilisateurModifie = utilisateurRepository.save(utilisateur);

        return UtilisateurAdminResponse.depuis(utilisateurModifie);
    }
    public String modifierMonUsername(String nouveauUsername) {
        String usernameConnecte = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        Utilisateur utilisateur = utilisateurRepository
                .findByUsername(usernameConnecte)
                .orElseThrow(() ->
                        new UtilisateurIntrouvableException("Utilisateur introuvable.")
                );

        modifierUsername(utilisateur.getId(), nouveauUsername);

        Utilisateur utilisateurModifie = utilisateurRepository
                .findById(utilisateur.getId())
                .orElseThrow(() ->
                        new UtilisateurIntrouvableException("Utilisateur introuvable.")
                );

        return jwtService.genererToken(utilisateurModifie);
    }
    public void supprimerUtilisateur(Long id) {

        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() ->
                        new UtilisateurIntrouvableException("Utilisateur introuvable.")
                );

        // Récupérer l'identifiant de l'admin connecté
        String usernameConnecte = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        // Empêcher la suppression de son propre compte
        if (utilisateur.getUsername().equals(usernameConnecte)) {
            throw new IllegalArgumentException(
                    "Vous ne pouvez pas supprimer votre propre compte."
            );
        }

        // Empêcher la suppression d'un autre administrateur
        if (utilisateur.getRole().equals("ADMIN")) {
            throw new IllegalArgumentException(
                    "Vous ne pouvez pas supprimer un autre administrateur."
            );
        }

        // Supprimer d'abord toutes les tâches dans Task Service
        taskServiceClient.supprimerToutesLesTaches(utilisateur.getUsername());

        // Supprimer ensuite l'utilisateur dans Auth Service
        utilisateurRepository.delete(utilisateur);
    }
    public void modifierMotDePasse(
            Long id,
            String nouveauMotDePasse
    ) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() ->
                        new UtilisateurIntrouvableException("Utilisateur introuvable.")
                );

        utilisateur.setPassword(passwordEncoder.encode(nouveauMotDePasse));

        utilisateurRepository.save(utilisateur);
    }
    public void modifierMonMotDePasse(
            String ancienMotDePasse,
            String nouveauMotDePasse
    ) {
        String usernameConnecte = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        Utilisateur utilisateur = utilisateurRepository
                .findByUsername(usernameConnecte)
                .orElseThrow(() ->
                        new UtilisateurIntrouvableException("Utilisateur introuvable.")
                );

        // Vérifier l'ancien mot de passe
        if (!passwordEncoder.matches(
                ancienMotDePasse,
                utilisateur.getPassword()
        )) {
            throw new InfosIncorrectesException(
                    "Ancien mot de passe incorrect."
            );
        }

        // Enregistrer le nouveau mot de passe
        utilisateur.setPassword(
                passwordEncoder.encode(nouveauMotDePasse)
        );

        utilisateurRepository.save(utilisateur);
    }
}