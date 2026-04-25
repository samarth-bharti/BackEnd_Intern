package com.assignment.backendassignment.dto;

import jakarta.validation.constraints.Max;

import jakarta.validation.constraints.Min;

import jakarta.validation.constraints.NotBlank;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class CreateCommentRequest        {

    @NotNull (message=" authorId  isrequired")

    private Long authorId;

    @NotBlank ( message = " content is required ")

    @Size(  max = 2000 , message= " content  must be 2000 characters or lesd " )
    private String content;

    @NotNull (message = " depth Level is required"  )
    @Min( value =0,  message ="depthLevel cannot be negative")
    @Max( value = 20 , message ="depthLevel must be 20 or less ")
    private Integer depthLevel;

    private Boolean isBot = false;

    private Long botId;

    private Long replyToUserId;

    
}
