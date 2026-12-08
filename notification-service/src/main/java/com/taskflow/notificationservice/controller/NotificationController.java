package com.taskflow.notificationservice.controller;

import com.taskflow.notificationservice.entity.Notification;
import com.taskflow.notificationservice.service.NotificationService;
import com.taskflow.notificationservice.service.NotificationStreamService;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final NotificationStreamService notificationStreamService;
    public NotificationController(
            NotificationService notificationService,
            NotificationStreamService notificationStreamService
    ) {
        this.notificationService = notificationService;
        this.notificationStreamService = notificationStreamService;
    }

    @GetMapping
    public Flux<Notification> afficherNotifications() {

        return ReactiveSecurityContextHolder.getContext()
                .map(context -> context.getAuthentication().getName())
                .flatMapMany(username ->
                        notificationService.afficherParUtilisateur(username)
                );
    }
    @PatchMapping("/{id}/lue")
    public Mono<Notification> marquerCommeLue(
            @PathVariable Long id
    ) {

        return ReactiveSecurityContextHolder.getContext()
                .map(context -> context.getAuthentication().getName())
                .flatMap(username ->
                        notificationService.marquerCommeLue(id, username)
                );
    }
    @GetMapping("/non-lues")
    public Flux<Notification> afficherNotificationsNonLues() {

        return ReactiveSecurityContextHolder.getContext()
                .map(context -> context.getAuthentication().getName())
                .flatMapMany(username ->
                        notificationService.afficherNonLues(username)
                );
    }
    @GetMapping("/lues")
    public Flux<Notification> afficherNotificationsLues() {

        return ReactiveSecurityContextHolder.getContext()
                .map(context -> context.getAuthentication().getName())
                .flatMapMany(username ->
                        notificationService.afficherLues(username)
                );
    }
    @DeleteMapping("/{id}")
    public Mono<Void> supprimerNotification(
            @PathVariable Long id
    ) {

        return ReactiveSecurityContextHolder.getContext()
                .map(context -> context.getAuthentication().getName())
                .flatMap(username ->
                        notificationService.supprimerNotification(id, username)
                );
    }
    @GetMapping("/non-lues/count")
    public Mono<Long> compterNotificationsNonLues() {

        return ReactiveSecurityContextHolder.getContext()
                .map(context -> context.getAuthentication().getName())
                .flatMap(username ->
                        notificationService.compterNonLues(username)
                );
    }
    @PatchMapping("/lues")
    public Mono<Void> marquerToutesCommeLues() {

        return ReactiveSecurityContextHolder.getContext()
                .map(context -> context.getAuthentication().getName())
                .flatMap(username ->
                        notificationService.marquerToutesCommeLues(username)
                );
    }
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<Notification>> ecouterNotifications() {

        return ReactiveSecurityContextHolder.getContext()
                .map(context -> context.getAuthentication().getName())
                .flatMapMany(username ->
                        notificationStreamService.ecouter()
                                .filter(notification ->
                                        notification.username().equals(username)
                                )
                                .map(notification ->
                                        ServerSentEvent.<Notification>builder()
                                                .event("notification")
                                                .data(notification)
                                                .build()
                                )
                );
    }
}