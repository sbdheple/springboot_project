package com.bragboard.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "auth_sessions")
public class AuthSession {
    @Id
    private String token;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id", nullable = false)
    private Profile profile;

    private Instant expiresAt;

    protected AuthSession() {
    }

    public AuthSession(String token, Profile profile, Instant expiresAt) {
        this.token = token;
        this.profile = profile;
        this.expiresAt = expiresAt;
    }

    public String getToken() { return token; }
    public Profile getProfile() { return profile; }
    public Instant getExpiresAt() { return expiresAt; }
}
