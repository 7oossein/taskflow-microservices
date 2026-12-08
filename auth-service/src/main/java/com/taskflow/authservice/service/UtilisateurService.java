package com.taskflow.authservice.service;

import com.taskflow.authservice.entity.Utilisateur;
import com.taskflow.authservice.exception.EmailDejaExistantException;
import com.taskflow.authservice.exception.InfosIncorrectesException;
import com.taskflow.authservice.exception.UsernameDejaExistantException;
import com.taskflow.authservice.exception.UtilisateurIntrouvableException;
import com.taskflow.authservice.repository.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    public UtilisateurService(
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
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
                        new InfosIncorrectesException("Username ou mot de passe incorrecte(s).")
                );

        if (!passwordEncoder.matches(password, utilisateur.getPassword())) {
            throw new InfosIncorrectesException("Username ou mot de passe incorrecte(s).");
        }

        return jwtService.genererToken(utilisateur);
    }
}