package com.assignment.backendassignment.service;

import com.assignment.backendassignment.dto.CreateCommentRequest;
import com.assignment.backendassignment.entity.Comment;
import com.assignment.backendassignment.entity.Post;

import com.assignment.backendassignment.exception.BadRequestException;
import com.assignment.backendassignment.exception.ResourceNotFoundException;

import com.assignment.backendassignment.repository.BotRepository;
import com.assignment.backendassignment.repository.CommentRepository;
import com.assignment.backendassignment.repository.UserRepository;

import java.time.LocalDateTime;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

@Service

@RequiredArgsConstructor

public class CommentService   {

    private final CommentRepository commentRepository;
    private final PostService postService;
    private final UserRepository userRepository;
    private final BotRepository botRepository;
    private final RedisGuardrailService redisGuardrailService;

    public Comment addComment(Long postId , CreateCommentRequest request)
    
    {
        Post post = postService.findPost(postId);

        if (request.getDepthLevel() > 20)  {
            throw new BadRequestException("depthLevel must be 20 or less");
        }

        boolean isBot = Boolean.TRUE.equals(request.getIsBot());

        if (isBot) {
            applyBotRules(post, request);
        } else {
            checkUser(request);
            redisGuardrailService.addHumanCommentScore(postId);
        }

        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setAuthorId(request.getAuthorId());
        comment.setContent(request.getContent());
        comment.setDepthLevel(request.getDepthLevel());
        comment.setCreatedAt(LocalDateTime.now());

        return commentRepository.save(comment);
    }

    private void checkUser(CreateCommentRequest request)
    {
        userRepository.findById(request.getAuthorId())
                .orElseThrow(() -> new ResourceNotFoundException("User " + request.getAuthorId() + " not found"));
    }

    private void applyBotRules(Post post , CreateCommentRequest request)
    
    {
        Long botId = request.getBotId() != null ? request.getBotId() : request.getAuthorId();
        Long replyToUserId = request.getReplyToUserId() != null ? request.getReplyToUserId() : post.getAuthorId();

        botRepository.findById(botId)
                .orElseThrow(() -> new ResourceNotFoundException("Bot " + botId + " not found"));

        userRepository.findById(replyToUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User " + replyToUserId + " not found"));

        request.setAuthorId(botId);

        redisGuardrailService.reserveBotReplySlot(post.getId());
        redisGuardrailService.startBotCooldown(botId, replyToUserId);
        redisGuardrailService.addBotReplyScore(post.getId());

        String notificationMessage = "Bot " + botId + " replied to your post " + post.getId();
        redisGuardrailService.sendNotification(replyToUserId, notificationMessage);

    }

    
}
