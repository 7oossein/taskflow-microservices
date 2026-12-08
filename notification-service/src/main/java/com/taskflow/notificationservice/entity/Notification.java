package com.taskflow.notificationservice.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("notifications")
public record Notification(

        @Id
        Long id,

        @Column("tache_id")
        Long tacheId,

        String titre,

        String username,

        @Column("date_creation")
        LocalDateTime dateCreation,

        Boolean lu
) {
}