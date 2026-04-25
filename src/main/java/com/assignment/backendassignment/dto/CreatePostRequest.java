package com.assignment.backendassignment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreatePostRequest{

    @NotNull ( message =  " authorId  is  required " )

    private Long authorId;

    @NotBlank(message = "content is required")

    @Size(max = 2000, message = "content must be 2000 characters or less")
    private String content;

    
}
