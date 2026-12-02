package com.bragboard.dto;

import java.time.Instant;
import java.util.UUID;

public record CommentResponse(
        UUID id,
        UUID shoutoutId,
        UUID userId,
        UUID parentCommentId,
        String content,
        Instant createdAt,
        ProfileResponse user) {
}
