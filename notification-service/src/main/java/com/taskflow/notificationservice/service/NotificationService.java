package com.taskflow.notificationservice.service;

import com.taskflow.notificationservice.entity.Notification;
import com.taskflow.notificationservice.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository){
        this.notificationRepository=notificationRepository;
    }

    public Mono<Notification> ajouter(Notification notification) {
        return notificationRepository.save(notification);
    }

    public Flux<Notification> afficherParUtilisateur(String username) {
        return notificationRepository.findByUsername(username);
    }

    public Mono<Notification> marquerCommeLue(Long id,String username){
        return notificationRepository.findByIdAndUsername(id, username).flatMap(notification -> {

            Notification notificationModifiee = new Notification(
                    notification.id(),
                    notification.tacheId(),
                    notification.titre(),
                    notification.username(),
                    notification.dateCreation(),
                    true
            );

            return notificationRepository.save(notificationModifiee);
        });
    }
    public Flux<Notification> afficherNonLues(String username) {
        return notificationRepository.findByUsernameAndLuFalse(username);
    }
    public Flux<Notification> afficherLues(String username) {
        return notificationRepository.findByUsernameAndLuTrue(username);
    }
    public Mono<Void> supprimerNotification(Long id, String username) {

        return notificationRepository.findByIdAndUsername(id, username)
                .flatMap(notification ->
                        notificationRepository.delete(notification)
                );
    }
    public Mono<Long> compterNonLues(String username) {
        return notificationRepository.countByUsernameAndLuFalse(username);
    }
    public Mono<Void> marquerToutesCommeLues(String username) {

        return notificationRepository.findByUsernameAndLuFalse(username)
                .flatMap(notification -> {

                    Notification notificationModifiee = new Notification(
                            notification.id(),
                            notification.tacheId(),
                            notification.titre(),
                            notification.username(),
                            notification.dateCreation(),
                            true
                    );

                    return notificationRepository.save(notificationModifiee);
                })
                .then();
    }
}