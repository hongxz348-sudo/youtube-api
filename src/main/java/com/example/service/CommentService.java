
package com.example.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.entity.Comment;
import com.example.repository.CommentRepository;

@Service
public class CommentService {

    private final CommentRepository commentRepository;

    public CommentService(CommentRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    // Create
    public Comment createComment(Comment comment) {
        return commentRepository.save(comment);
    }

    // Read all
    public List<Comment> getComments() {
        return commentRepository.findAll();
    }

    // Read one
    public Comment getComment(UUID id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
    }

    // Update
    public Comment updateComment(UUID id, Comment updatedComment) {

        Comment existingComment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        existingComment.setContent(updatedComment.getContent());

        return commentRepository.save(existingComment);
    }

    // Delete
    public void deleteComment(UUID id) {
        commentRepository.deleteById(id);
    }
}
