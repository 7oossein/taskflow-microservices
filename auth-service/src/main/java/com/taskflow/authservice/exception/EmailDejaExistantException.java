package com.taskflow.authservice.exception;

public class EmailDejaExistantException extends RuntimeException{
    public EmailDejaExistantException(String message){
        super(message);
    }
}
