package com.taskflow.taskservice.contracts;

public record TacheCreeeEvent(
        Long tacheId,
        String titre,
        String username
) {
}