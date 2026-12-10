package com.taskflow.taskservice.service;

import com.taskflow.taskservice.contracts.TacheCreeeEvent;
import com.taskflow.taskservice.contracts.TacheModifieeEvent;
import com.taskflow.taskservice.contracts.TacheSupprimeeEvent;
import com.taskflow.taskservice.entity.Tache;
import com.taskflow.taskservice.repository.TacheRepository;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import com.taskflow.taskservice.exception.TacheIntrouvableException;
import java.util.List;

@Service
public class TacheService {

    private final TacheRepository tacheRepository;
    private final RabbitTemplate rabbitTemplate;
    public TacheService(TacheRepository tacheRepository, RabbitTemplate rabbitTemplate) {
        this.tacheRepository = tacheRepository;
        this.rabbitTemplate = rabbitTemplate;
    }
    public List<Tache> afficherTaches(String username) {
        return tacheRepository.findByUsername(username);
    }
    public Tache creerTache(Tache tache, String username) {

        tache.setUsername(username);
        tache.setTerminee(false);

        Tache tacheEnregistree = tacheRepository.save(tache);

        TacheCreeeEvent event = new TacheCreeeEvent(
                tacheEnregistree.getId(),
                tacheEnregistree.getTitre(),
                tacheEnregistree.getUsername()
        );

        rabbitTemplate.convertAndSend(
                "taskflow.events",
                "task.created",
                event
        );

        return tacheEnregistree;
    }
    public Tache trouverTache(Long id, String username, boolean isAdmin) {

        if (isAdmin) {
            return tacheRepository.findById(id)
                    .orElseThrow(() ->
                            new TacheIntrouvableException("Tâche introuvable.")
                    );
        }

        return tacheRepository.findByIdAndUsername(id, username)
                .orElseThrow(() ->
                        new TacheIntrouvableException("Tâche introuvable.")
                );
    }
    public Tache modifierTache(
            Long id,
            Tache nouvellesDonnees,
            String username,
            boolean isAdmin
    ) {
        Tache tache = trouverTache(id, username, isAdmin);

        tache.setTitre(nouvellesDonnees.getTitre());
        tache.setDescription(nouvellesDonnees.getDescription());

        Tache tacheModifiee = tacheRepository.save(tache);

        TacheModifieeEvent event = new TacheModifieeEvent(
                tacheModifiee.getId(),
                tacheModifiee.getTitre(),
                tacheModifiee.getUsername()
        );

        rabbitTemplate.convertAndSend(
                "taskflow.events",
                "task.updated",
                event
        );

        return tacheModifiee;
    }

    public void supprimerTache(
            Long id,
            String username,
            boolean isAdmin
    ) {
        Tache tache = trouverTache(id, username, isAdmin);

        TacheSupprimeeEvent event = new TacheSupprimeeEvent(
                tache.getId(),
                tache.getTitre(),
                tache.getUsername()
        );

        rabbitTemplate.convertAndSend(
                "taskflow.events",
                "task.deleted",
                event
        );

        tacheRepository.delete(tache);
    }

    public Tache terminerTache(
            Long id,
            String username,
            boolean isAdmin
    ) {
        Tache tache = trouverTache(id, username, isAdmin);

        tache.setTerminee(true);

        return tacheRepository.save(tache);
    }

    public Tache reactiverTache(
            Long id,
            String username,
            boolean isAdmin
    ) {
        Tache tache = trouverTache(id, username, isAdmin);

        tache.setTerminee(false);

        return tacheRepository.save(tache);
    }
    @Transactional
    public void supprimerToutesLesTaches(String username) {
        tacheRepository.deleteByUsername(username);
    }
    @Transactional
    public void modifierUsername(
            String ancienUsername,
            String nouveauUsername
    ) {
        tacheRepository.modifierUsername(ancienUsername, nouveauUsername);
    }
    public List<Tache> afficherToutesLesTaches() {
        return tacheRepository.findAll();
    }

    public List<Tache> afficherTachesUtilisateur(String username) {
        return tacheRepository.findByUsername(username);
    }
}
