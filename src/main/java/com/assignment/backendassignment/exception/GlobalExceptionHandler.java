package com.assignment.backendassignment.exception;

import com.assignment.backendassignment.dto.ApiResponse;
import java.util.HashMap;


import java.util.Map;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;


import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;


import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice

public class GlobalExceptionHandler   {

    @ExceptionHandler(ResourceNotFoundException.class)

    public ResponseEntity<ApiResponse> handleNotFound(ResourceNotFoundException exception)
    
    {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
        
                .body(new ApiResponse(false, exception.getMessage(), null));
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse> handleBadRequest(BadRequestException exception)  {
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)

                .body(new ApiResponse(false, exception.getMessage(), null));
    }

    @ExceptionHandler(TooManyRequestsException.class)

    public ResponseEntity<ApiResponse> handleTooManyRequests(  TooManyRequestsException exception){
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(new ApiResponse(false, exception.getMessage(), null))  ;
    
            }

    @ExceptionHandler(MethodArgumentNotValidException.class)

    public ResponseEntity<ApiResponse> handleValidation(  MethodArgumentNotValidException exception){
        Map<String, String> errors =   new HashMap<>();

        for (FieldError fieldError : exception.getBindingResult().getFieldErrors())  {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
            
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse(false, "Please check the request data", errors));
    
            }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse> handleGeneral(Exception exception)   {

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)

                .body(new ApiResponse(false, "Something went wrong", null));
   
   
            }

        }
