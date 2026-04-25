package com.assignment.backendassignment.controller;

import com.assignment.backendassignment.dto.ApiResponse;
import com.assignment.backendassignment.dto.CreateCommentRequest;
import com.assignment.backendassignment.dto.CreatePostRequest;



import com.assignment.backendassignment.dto.LikeResponse;
import com.assignment.backendassignment.entity.Comment;

import com.assignment.backendassignment.entity.Post;

import com.assignment.backendassignment.service.CommentService;

import com.assignment.backendassignment.service.PostService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;


import org.springframework.web.bind.annotation.RestController;

@RestController

@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController{

    private final PostService postService;
    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<ApiResponse> createPost(@Valid @RequestBody CreatePostRequest request) {
        Post post = postService.createPost(request);

        ApiResponse response = new ApiResponse(true , " Post created  ", post ) ;
        return ResponseEntity.status(HttpStatus.CREATED).body(response);


    }

    @PostMapping("/{postId}/comments")

    public ResponseEntity<ApiResponse> addComment(@PathVariable Long postId,
                                                  @Valid @RequestBody CreateCommentRequest request)       
                                                {
        Comment comment = commentService.addComment(postId, request);


        ApiResponse response = new ApiResponse(true, "Comment added", comment);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);



   }

    @PostMapping("/{postId}/like")

    public ResponseEntity<ApiResponse> likePost(@PathVariable Long postId)       {

        LikeResponse likeResult= postService.likePost(postId) ;

        ApiResponse response =   new ApiResponse(true, "Post liked", likeResult);
        return ResponseEntity.ok(response) ;
}
}
