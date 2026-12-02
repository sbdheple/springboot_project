package com.bragboard.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ShoutoutResponse(
        UUID id,
        UUID senderId,
        String message,
        Instant createdAt,
        ProfileResponse sender,
        List<ProfileResponse> recipients,
        List<CommentResponse> comments,
        List<ReactionResponse> reactions) {
}
