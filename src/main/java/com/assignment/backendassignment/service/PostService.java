package com.assignment.backendassignment.service;

import com.assignment.backendassignment.dto.CreatePostRequest;
import com.assignment.backendassignment.dto.LikeResponse;
import com.assignment.backendassignment.entity.Post;

import com.assignment.backendassignment.exception.ResourceNotFoundException;
import com.assignment.backendassignment.repository.PostRepository;
import com.assignment.backendassignment.repository.UserRepository;

import java.time.LocalDateTime;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor

public class PostService   {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final RedisGuardrailService redisGuardrailService;

    public Post createPost(CreatePostRequest request)
    {
        userRepository.findById(request.getAuthorId())
                .orElseThrow(() -> new ResourceNotFoundException("User " + request.getAuthorId() + " not found"));

        Post post = new Post();
        post.setAuthorId(request.getAuthorId());
        post.setContent(request.getContent());
        post.setCreatedAt(LocalDateTime.now());

        return postRepository.save(post);
    }

    public LikeResponse likePost(Long postId)
    
    {
        Post post = findPost(postId);
        long viralityScore = redisGuardrailService.addLikeScore(post.getId());
        return new LikeResponse(post.getId(), viralityScore);
    }

    public Post findPost(Long postId)  {
        return postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post " + postId + " not found"));
    }
}
