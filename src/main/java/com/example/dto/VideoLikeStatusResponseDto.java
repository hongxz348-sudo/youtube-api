package com.example.dto;

public class VideoLikeStatusResponseDto {

    private final boolean liked;
    private final long likeCount;

    public VideoLikeStatusResponseDto(boolean liked, long likeCount) {
        this.liked = liked;
        this.likeCount = likeCount;
    }

    public boolean isLiked() {
        return liked;
    }

    public long getLikeCount() {
        return likeCount;
    }
}
