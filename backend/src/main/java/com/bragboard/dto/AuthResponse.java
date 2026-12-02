package com.bragboard.dto;

public record AuthResponse(String token, ProfileResponse user) {
}
