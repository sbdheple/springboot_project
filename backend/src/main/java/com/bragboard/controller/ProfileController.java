package com.bragboard.controller;

import com.bragboard.dto.ProfileResponse;
import com.bragboard.dto.ProfileUpdateRequest;
import com.bragboard.service.AuthService;
import com.bragboard.service.ProfileService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController {
    private final AuthService auth;
    private final ProfileService profiles;

    public ProfileController(AuthService auth, ProfileService profiles) {
        this.auth = auth;
        this.profiles = profiles;
    }

    @GetMapping
    public List<ProfileResponse> list(@RequestHeader(value = "Authorization", required = false) String authorization) {
        auth.requireProfile(authorization);
        return profiles.list();
    }

    @PutMapping("/me")
    public ProfileResponse update(@RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody ProfileUpdateRequest request) {
        return profiles.update(auth.requireProfile(authorization), request);
    }
}
