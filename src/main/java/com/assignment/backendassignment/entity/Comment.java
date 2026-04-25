package com.assignment.backendassignment.entity;

import jakarta.persistence.Column;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;

import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;


import lombok.NoArgsConstructor;

import lombok.Setter;

@Entity
@Table(name = "comments")

@Getter
@Setter 


@NoArgsConstructor

@AllArgsConstructor

public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long postId;

    @Column(nullable = false)
    private Long authorId;

    @Column(nullable = false, length = 2000)
    private String content;

    @Column(nullable = false)
    private Integer depthLevel;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    
}
