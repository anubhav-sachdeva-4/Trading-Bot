package org.anubhav.validators;

public class ValidationException extends RuntimeException{
    public ValidationException(String message){
        super(message);
    }
}
