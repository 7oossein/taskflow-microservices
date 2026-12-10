
package com.taskflow.taskservice.contracts;

public record TacheModifieeEvent(
        Long tacheId,
        String titre,
        String username
) {
}
