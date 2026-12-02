package com.bragboard.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "shoutouts")
public class Shoutout {
    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sender_id", nullable = false)
    private Profile sender;

    @Column(nullable = false, length = 1000)
    private String message;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "shoutout_recipients",
            joinColumns = @JoinColumn(name = "shoutout_id"),
            inverseJoinColumns = @JoinColumn(name = "recipient_id"))
    private Set<Profile> recipients = new LinkedHashSet<>();

    protected Shoutout() {
    }

    public Shoutout(Profile sender, String message, Set<Profile> recipients) {
        this.sender = sender;
        this.message = message;
        this.recipients = new LinkedHashSet<>(recipients);
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Profile getSender() { return sender; }
    public String getMessage() { return message; }
    public Instant getCreatedAt() { return createdAt; }
    public Set<Profile> getRecipients() { return recipients; }

    public void update(String message, Set<Profile> recipients) {
        this.message = message;
        this.recipients.clear();
        this.recipients.addAll(recipients);
    }
}
