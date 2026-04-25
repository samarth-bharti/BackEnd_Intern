package com.assignment.backendassignment.repository;

import com.assignment.backendassignment.entity.Comment;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long>{

    List<Comment> findByPostId(Long postId);
}
