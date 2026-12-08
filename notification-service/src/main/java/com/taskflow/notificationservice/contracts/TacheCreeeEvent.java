package com.taskflow.contracts;

public record TacheCreeeEvent(
        Long tacheId,
        String titre,
        String username
) {
}