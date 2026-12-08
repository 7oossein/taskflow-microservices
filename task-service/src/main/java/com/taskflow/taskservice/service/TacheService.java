package com.taskflow.taskservice.service;

import com.taskflow.taskservice.contracts.TacheCreeeEvent;
import com.taskflow.taskservice.entity.Tache;
import com.taskflow.taskservice.repository.TacheRepository;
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
    public Tache trouverTache(Long id, String username) {

        return tacheRepository.findByIdAndUsername(id, username)
                .orElseThrow(() ->
                        new TacheIntrouvableException("Tâche introuvable.")
                );
    }
    public Tache modifierTache(Long id, Tache nouvellesDonnees, String username) {

        Tache tache = trouverTache(id, username);

        tache.setTitre(nouvellesDonnees.getTitre());
        tache.setDescription(nouvellesDonnees.getDescription());

        return tacheRepository.save(tache);
    }
    public void supprimerTache(Long id, String username) {

        Tache tache = trouverTache(id, username);

        tacheRepository.delete(tache);
    }
    public Tache terminerTache(Long id, String username) {

        Tache tache = trouverTache(id, username);

        tache.setTerminee(true);

        return tacheRepository.save(tache);
    }
    public Tache reactiverTache(Long id, String username) {

        Tache tache = trouverTache(id, username);

        tache.setTerminee(false);

        return tacheRepository.save(tache);
    }

}
