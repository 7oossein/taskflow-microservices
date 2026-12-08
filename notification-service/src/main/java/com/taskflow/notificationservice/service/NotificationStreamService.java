package com.taskflow.notificationservice.service;

import com.taskflow.notificationservice.entity.Notification;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Service
public class NotificationStreamService {

    private final Sinks.Many<Notification> sink =
            Sinks.many().multicast().onBackpressureBuffer();

    public void publier(Notification notification) {
        sink.tryEmitNext(notification);
    }

    public Flux<Notification> ecouter() {
        return sink.asFlux();
    }
}