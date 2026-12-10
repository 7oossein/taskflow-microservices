
package com.taskflow.authservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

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
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<String> gererMethodeNonSupportee(
            HttpRequestMethodNotSupportedException exception) {

        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .body("Méthode HTTP non autorisée pour cette URL.");
    }
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<String> gererIdentifiantInvalide(
            MethodArgumentTypeMismatchException exception) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("Identifiant invalide");
    }
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<String> gererUrlInexistante(
            NoResourceFoundException exception) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("Cette URL n'existe pas.");
    }
}
