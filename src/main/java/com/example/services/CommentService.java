package com.example.services;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.dto.CommentRequestDto;
import com.example.dto.CommentResponseDto;
import com.example.dto.CommentUpdateRequestDto;
import com.example.entity.AppUser;
import com.example.entity.Comment;
import com.example.entity.Video;
import com.example.entity.VideoVisibility;
import com.example.repository.AppUserRepository;
import com.example.repository.CommentRepository;
import com.example.repository.VideoRepository;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final AppUserRepository appUserRepository;
    private final VideoRepository videoRepository;

    public CommentService(
            CommentRepository commentRepository,
            AppUserRepository appUserRepository,
            VideoRepository videoRepository) {
        this.commentRepository = commentRepository;
        this.appUserRepository = appUserRepository;
        this.videoRepository = videoRepository;
    }

    @Transactional
    public CommentResponseDto createComment(
            CommentRequestDto request,
            Authentication authentication) {
        AppUser user = getCurrentUser(authentication);
        Video video = findVideo(request.getVideoId());

        if (!canAccessVideo(video, authentication)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to comment on this video");
        }

        Comment comment = new Comment();
        comment.setUser(user);
        comment.setVideo(video);
        comment.setContent(request.getContent().trim());

        if (request.getParentCommentId() != null) {
            Comment parentComment = findComment(
                    request.getParentCommentId());

            if (!parentComment.getVideo().getId().equals(video.getId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Parent comment does not belong to this video");
            }

            if (parentComment.getParentComment() != null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Replies cannot have their own replies");
            }

            comment.setParentComment(parentComment);
        }

        return toResponse(commentRepository.save(comment));
    }

    @Transactional(readOnly = true)
    public List<CommentResponseDto> getComments(
            UUID videoId,
            Authentication authentication) {
        Video video = findVideo(videoId);

        if (!canAccessVideo(video, authentication)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to view comments for this video");
        }

        return commentRepository
                .findByVideo_IdAndParentCommentIsNullOrderByCreatedAtDesc(
                        videoId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CommentResponseDto getComment(
            UUID id,
            Authentication authentication) {
        Comment comment = findComment(id);

        if (!canAccessVideo(comment.getVideo(), authentication)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to view this comment");
        }

        return toResponse(comment);
    }

    @Transactional(readOnly = true)
    public List<CommentResponseDto> getReplies(
            UUID commentId,
            Authentication authentication) {
        Comment parentComment = findComment(commentId);

        if (!canAccessVideo(
                parentComment.getVideo(),
                authentication)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to view replies");
        }

        return commentRepository
                .findByParentComment_IdOrderByCreatedAtAsc(commentId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CommentResponseDto updateComment(
            UUID id,
            CommentUpdateRequestDto request,
            Authentication authentication) {
        Comment comment = findComment(id);
        AppUser user = getCurrentUser(authentication);

        if (!comment.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only update your own comments");
        }

        comment.setContent(request.getContent().trim());
        return toResponse(commentRepository.save(comment));
    }

    @Transactional
    public void deleteComment(UUID id, Authentication authentication) {
        Comment comment = findComment(id);
        AppUser user = getCurrentUser(authentication);

        if (!comment.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only delete your own comments");
        }

        if (comment.getParentComment() == null) {
            commentRepository.deleteByParentComment_Id(comment.getId());
        }

        commentRepository.delete(comment);
    }

    private AppUser getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication is required");
        }

        return appUserRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found"));
    }

    private Video findVideo(UUID id) {
        return videoRepository.findById(id)
                .orElseThrow(() -> notFound("Video"));
    }

    private Comment findComment(UUID id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> notFound("Comment"));
    }

    private ResponseStatusException notFound(String resource) {
        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                resource + " not found");
    }

    private boolean canAccessVideo(
            Video video,
            Authentication authentication) {
        if (video.getVisibility() == VideoVisibility.PUBLIC) {
            return true;
        }

        return authentication != null
                && !(authentication instanceof AnonymousAuthenticationToken)
                && video.getUploader().getEmail()
                        .equals(authentication.getName());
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
