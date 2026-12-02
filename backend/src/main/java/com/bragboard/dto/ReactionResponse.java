package com.bragboard.dto;

import java.util.UUID;

public record ReactionResponse(UUID id, UUID shoutoutId, UUID userId, String type) {
}
