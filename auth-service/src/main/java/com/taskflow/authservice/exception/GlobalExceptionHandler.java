
package com.taskflow.authservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UtilisateurIntrouvableException.class)
    public ResponseEntity<String> gererUtilisateurIntrouvable(
            UtilisateurIntrouvableException exception) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(exception.getMessage());
    }
    @ExceptionHandler(UsernameDejaExistantException.class)
    public ResponseEntity<String> gererUsernameDejaExistant(
            UsernameDejaExistantException exception) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(exception.getMessage());
    }
    @ExceptionHandler(EmailDejaExistantException.class)
    public ResponseEntity<String> gererEmailDejaExistant(
            EmailDejaExistantException exception) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(exception.getMessage());
    }
    @ExceptionHandler(InfosIncorrectesException.class)
    public ResponseEntity<String> gererInfosIncorrectes(
            InfosIncorrectesException exception) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(exception.getMessage());
    }
}
