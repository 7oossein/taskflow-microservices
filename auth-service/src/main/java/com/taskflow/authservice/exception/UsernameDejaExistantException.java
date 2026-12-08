package com.taskflow.authservice.exception;

public class UsernameDejaExistantException extends RuntimeException{
    public UsernameDejaExistantException(String message){
        super(message);
    }
}
