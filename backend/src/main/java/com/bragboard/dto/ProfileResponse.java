package com.bragboard.dto;

import java.time.Instant;
import java.util.UUID;

public record ProfileResponse(UUID id, String name, String email, String department, String role, Instant joinedAt) {
}
