package com.bragboard.dto;

import java.util.List;

public record WorkspaceResponse(ProfileResponse profile, List<ProfileResponse> profiles, List<ShoutoutResponse> shoutouts) {
}
