package com.bragboard.service;

import com.bragboard.dto.AuthResponse;
import com.bragboard.dto.LoginRequest;
import com.bragboard.dto.ProfileResponse;
import com.bragboard.dto.SignUpRequest;
import com.bragboard.entity.AuthSession;
import com.bragboard.entity.Profile;
import com.bragboard.repository.AuthSessionRepository;
import com.bragboard.repository.ProfileRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final ProfileRepository profiles;
    private final AuthSessionRepository sessions;
    private final PasswordEncoder passwordEncoder;
    private final ResponseMapper mapper;

    public AuthService(ProfileRepository profiles, AuthSessionRepository sessions,
            PasswordEncoder passwordEncoder, ResponseMapper mapper) {
        this.profiles = profiles;
        this.sessions = sessions;
        this.passwordEncoder = passwordEncoder;
        this.mapper = mapper;
    }

    @Transactional
    public AuthResponse register(SignUpRequest request) {
        if (profiles.existsByEmailIgnoreCase(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }
        Profile profile = profiles.save(new Profile(UUID.randomUUID(), request.name().trim(),
                request.email().trim().toLowerCase(), request.department().trim(), "employee",
                Instant.now(), passwordEncoder.encode(request.password())));
        return createSession(profile);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Profile profile = profiles.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password."));
        if (!passwordEncoder.matches(request.password(), profile.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }
        return createSession(profile);
    }

    @Transactional(readOnly = true)
    public Profile requireProfile(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sign in to continue.");
        }
        String token = authorization.substring(7).trim();
        AuthSession session = sessions.findById(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session is invalid or expired."));
        if (!session.getExpiresAt().isAfter(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session is invalid or expired.");
        }
        return profiles.findById(session.getProfile().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session is invalid or expired."));
    }

    @Transactional
    public void logout(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return;
        }
        sessions.deleteById(authorization.substring(7).trim());
    }

    public ProfileResponse profile(Profile profile) {
        return mapper.toProfile(profile);
    }

    private AuthResponse createSession(Profile profile) {
        String token = UUID.randomUUID().toString();
        sessions.save(new AuthSession(token, profile, Instant.now().plus(12, ChronoUnit.HOURS)));
        return new AuthResponse(token, mapper.toProfile(profile));
    }
}
