package com.bragboard.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "comments")
public class Comment {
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_comment_id")
    private Comment parentComment;

    @Column(nullable = false, length = 500)
    private String content;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Comment() {
    }

    public Comment(Shoutout shoutout, Profile user, Comment parentComment, String content) {
        this.shoutout = shoutout;
        this.user = user;
        this.parentComment = parentComment;
        this.content = content;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Shoutout getShoutout() { return shoutout; }
    public Profile getUser() { return user; }
    public Comment getParentComment() { return parentComment; }
    public String getContent() { return content; }
    public Instant getCreatedAt() { return createdAt; }
    public void setContent(String content) { this.content = content; }
}
