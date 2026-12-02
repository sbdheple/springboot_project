package com.bragboard.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ReactionRequest(@NotBlank @Pattern(regexp = "like|clap|star") String type) {
}
