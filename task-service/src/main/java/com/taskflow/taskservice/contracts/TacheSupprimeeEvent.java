
package com.taskflow.taskservice.contracts;

public record TacheSupprimeeEvent(
        Long tacheId,
        String titre,
        String username
) {
}
