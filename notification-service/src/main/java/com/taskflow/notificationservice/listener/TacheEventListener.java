package com.taskflow.notificationservice.listener;

import com.taskflow.contracts.TacheCreeeEvent;
import com.taskflow.notificationservice.config.RabbitMQConfig;
import com.taskflow.notificationservice.contracts.TacheModifieeEvent;
import com.taskflow.notificationservice.contracts.TacheSupprimeeEvent;
import com.taskflow.notificationservice.entity.Notification;
import com.taskflow.notificationservice.service.NotificationService;
import com.taskflow.notificationservice.service.NotificationStreamService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class TacheEventListener {
    private final NotificationService notificationService;
    private final NotificationStreamService notificationStreamService;
    public TacheEventListener(
            NotificationService notificationService,
            NotificationStreamService notificationStreamService
    ) {
        this.notificationService = notificationService;
        this.notificationStreamService = notificationStreamService;
    }
    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void recevoirTacheCreee(TacheCreeeEvent event) {

        Notification notification = new Notification(
                null,
                event.tacheId(),
                event.titre(),
                event.username(),
                LocalDateTime.now(),
                false
        );

        Notification notificationEnregistree =
                notificationService.ajouter(notification).block();
        notificationStreamService.publier(notificationEnregistree);
        System.out.println("Notification enregistrée dans PostgreSQL !");
        System.out.println("ID : " + notificationEnregistree.id());
    }
    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void recevoirTacheModifiee(TacheModifieeEvent event) {

        Notification notification = new Notification(
                null,
                event.tacheId(),
                "Votre tâche a été modifiée : " + event.titre(),
                event.username(),
                LocalDateTime.now(),
                false
        );

        Notification notificationEnregistree =
                notificationService.ajouter(notification).block();

        notificationStreamService.publier(notificationEnregistree);
        System.out.println("Notification enregistrée dans PostgreSQL !");
        System.out.println("ID : " + notificationEnregistree.id());
    }
    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void recevoirTacheSupprimee(TacheSupprimeeEvent event) {

        Notification notification = new Notification(
                null,
                event.tacheId(),
                "Votre tâche a été supprimée : " + event.titre(),
                event.username(),
                LocalDateTime.now(),
                false
        );

        Notification notificationEnregistree =
                notificationService.ajouter(notification).block();

        notificationStreamService.publier(notificationEnregistree);
        System.out.println("Notification enregistrée dans PostgreSQL !");
        System.out.println("ID : " + notificationEnregistree.id());
    }
}