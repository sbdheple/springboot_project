package com.bragboard.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "reactions", uniqueConstraints = @UniqueConstraint(
        name = "uk_reaction_post_user_type", columnNames = {"shoutout_id", "user_id", "type"}))
public class Reaction {
    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shoutout_id", nullable = false)
    private Shoutout shoutout;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private Profile user;

    @Column(nullable = false, length = 10)
    private String type;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Reaction() {
    }

    public Reaction(Shoutout shoutout, Profile user, String type) {
        this.shoutout = shoutout;
        this.user = user;
        this.type = type;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Shoutout getShoutout() { return shoutout; }
    public Profile getUser() { return user; }
    public String getType() { return type; }
}
