package com.taskflow.notificationservice.contracts;

public record TacheSupprimeeEvent(
        Long tacheId,
        String titre,
        String username
) {
}