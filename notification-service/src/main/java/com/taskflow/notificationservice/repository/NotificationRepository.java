package com.taskflow.notificationservice.repository;

import com.taskflow.notificationservice.entity.Notification;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface NotificationRepository
        extends ReactiveCrudRepository<Notification, Long> {

    Flux<Notification> findByUsername(String username);
    Mono<Notification> findByIdAndUsername(Long id, String username);
    Flux<Notification> findByUsernameAndLuFalse(String username);
    Flux<Notification> findByUsernameAndLuTrue(String username);
    Mono<Long> countByUsernameAndLuFalse(String username);
}