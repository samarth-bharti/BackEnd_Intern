package com.assignment.backendassignment.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ApiResponse   {

    private boolean success;
    private String message;
    private Object data;
}
