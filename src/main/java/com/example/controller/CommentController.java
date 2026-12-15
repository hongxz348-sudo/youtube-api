package com.example.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.entity.Comment;
import com.example.service.CommentService;

@RestController 
@RequestMapping("/api/comments")
public class CommentController {

    //Injection Constructor
    private final CommentService commentService;
    public CommentController(CommentService commentService){
        this.commentService = commentService;
    }


    //Create comment
    @PostMapping 
    public ResponseEntity<Comment> createComment(@RequestBody Comment comment){
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(commentService.createComment(comment));
    }

    //Get comments
    @GetMapping
    public ResponseEntity<List<Comment>> getComments(){
        return ResponseEntity.ok(commentService.getComments());
    }

    //Get comment
    @GetMapping("/{commentId}")
    public ResponseEntity<Comment> getComment(@PathVariable UUID commentId){
        return ResponseEntity.ok(commentService.getComment(commentId));
    }

    //Update comment
    @PutMapping("/{commentId}")
    public ResponseEntity<Comment> updateComment(@PathVariable UUID commentId,@RequestBody Comment comment){
        return ResponseEntity.ok(commentService.updateComment(commentId,comment));
    }

    //Update comment
    @DeleteMapping("/{commentId}")
    public ResponseEntity<String> deleteComment(@PathVariable UUID commentId){
        commentService.deleteComment(commentId);
        return ResponseEntity.ok("Comment deleted successfully");
    }


}
