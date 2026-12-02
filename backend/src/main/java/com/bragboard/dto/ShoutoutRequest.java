package com.bragboard.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

public record ShoutoutRequest(
        @NotBlank @Size(min = 10, max = 1000) String message,
        @NotEmpty @Size(max = 50) List<UUID> recipientIds) {
}
