package com.assignment.backendassignment.exception;

public class TooManyRequestsException extends RuntimeException{

    public TooManyRequestsException(String message){

        super(message);
    }
    
}
