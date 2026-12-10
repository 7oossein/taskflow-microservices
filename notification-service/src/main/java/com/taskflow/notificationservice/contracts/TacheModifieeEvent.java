
package com.taskflow.notificationservice.contracts;

public record TacheModifieeEvent(
        Long tacheId,
        String titre,
        String username
) {
}
