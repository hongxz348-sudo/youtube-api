package com.example.dashboard.services;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.dashboard.dto.DashboardCommentReplyRequestDto;
import com.example.dto.CommentResponseDto;
import com.example.entity.AppUser;
import com.example.entity.Comment;
import com.example.repository.AppUserRepository;
import com.example.repository.CommentRepository;

@Service
public class DashboardCommentService {

    private final CommentRepository commentRepository;
    private final AppUserRepository appUserRepository;

    public DashboardCommentService(
            CommentRepository commentRepository,
            AppUserRepository appUserRepository) {
        this.commentRepository = commentRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional(readOnly = true)
    public Page<CommentResponseDto> getMyComments(
            Authentication authentication,
            UUID videoId,
            String keyword,
            int page,
            int size) {
        validatePagination(page, size);

        String searchKeyword =
                keyword == null || keyword.isBlank() ? null : keyword.trim();
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdAt").descending());

        return commentRepository.findDashboardComments(
                authentication.getName(),
                videoId,
                searchKeyword,
                pageable)
                .map(this::toResponse);
    }

    @Transactional
    public CommentResponseDto replyToComment(
            UUID commentId,
            DashboardCommentReplyRequestDto request,
            Authentication authentication) {
        Comment parentComment = findComment(commentId);
        verifyVideoOwner(parentComment, authentication);

        if (parentComment.getParentComment() != null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Replies cannot have their own replies");
        }

        AppUser owner = appUserRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found"));

        Comment reply = new Comment();
        reply.setUser(owner);
        reply.setVideo(parentComment.getVideo());
        reply.setParentComment(parentComment);
        reply.setContent(request.getContent().trim());

        return toResponse(commentRepository.save(reply));
    }

    @Transactional
    public void deleteComment(
            UUID commentId,
            Authentication authentication) {
        Comment comment = findComment(commentId);
        verifyVideoOwner(comment, authentication);

        if (comment.getParentComment() == null) {
            commentRepository.deleteByParentComment_Id(comment.getId());
        }

        commentRepository.delete(comment);
    }

    private Comment findComment(UUID commentId) {
        return commentRepository.findById(commentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Comment not found"));
    }

    private void verifyVideoOwner(
            Comment comment,
            Authentication authentication) {
        if (!comment.getVideo().getUploader().getEmail()
                .equals(authentication.getName())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only manage comments on your own videos");
        }
    }

    private void validatePagination(int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("Page must not be negative");
        }

        if (size < 1 || size > 50) {
            throw new IllegalArgumentException(
                    "Size must be between 1 and 50");
        }
    }

    private CommentResponseDto toResponse(Comment comment) {
        return new CommentResponseDto(
                comment.getId(),
                comment.getContent(),
                comment.getVideo().getId(),
                comment.getUser().getId(),
                comment.getUser().getUsername(),
                comment.getParentComment() == null
                        ? null
                        : comment.getParentComment().getId(),
                commentRepository.countByParentComment_Id(comment.getId()),
                comment.getCreatedAt());
    }
}
