CREATE DATABASE IF NOT EXISTS bragboard;
USE bragboard;

CREATE TABLE IF NOT EXISTS profiles (
    id CHAR(36) NOT NULL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    department VARCHAR(80) NOT NULL,
    role VARCHAR(20) NOT NULL,
    joined_at TIMESTAMP(6) NOT NULL,
    password_hash VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS shoutouts (
    id CHAR(36) NOT NULL PRIMARY KEY,
    sender_id CHAR(36) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT fk_shoutout_sender FOREIGN KEY (sender_id) REFERENCES profiles(id)
);

CREATE TABLE IF NOT EXISTS shoutout_recipients (
    shoutout_id CHAR(36) NOT NULL,
    recipient_id CHAR(36) NOT NULL,
    PRIMARY KEY (shoutout_id, recipient_id),
    CONSTRAINT fk_recipient_shoutout FOREIGN KEY (shoutout_id) REFERENCES shoutouts(id) ON DELETE CASCADE,
    CONSTRAINT fk_recipient_profile FOREIGN KEY (recipient_id) REFERENCES profiles(id)
);

CREATE TABLE IF NOT EXISTS comments (
    id CHAR(36) NOT NULL PRIMARY KEY,
    shoutout_id CHAR(36) NOT NULL,
    user_id CHAR(36) NOT NULL,
    parent_comment_id CHAR(36),
    content VARCHAR(500) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT fk_comment_shoutout FOREIGN KEY (shoutout_id) REFERENCES shoutouts(id) ON DELETE CASCADE,
    CONSTRAINT fk_comment_user FOREIGN KEY (user_id) REFERENCES profiles(id),
    CONSTRAINT fk_comment_parent FOREIGN KEY (parent_comment_id) REFERENCES comments(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS reactions (
    id CHAR(36) NOT NULL PRIMARY KEY,
    shoutout_id CHAR(36) NOT NULL,
    user_id CHAR(36) NOT NULL,
    type VARCHAR(10) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT uk_reaction_post_user_type UNIQUE (shoutout_id, user_id, type),
    CONSTRAINT fk_reaction_shoutout FOREIGN KEY (shoutout_id) REFERENCES shoutouts(id) ON DELETE CASCADE,
    CONSTRAINT fk_reaction_user FOREIGN KEY (user_id) REFERENCES profiles(id)
);

CREATE TABLE IF NOT EXISTS auth_sessions (
    token VARCHAR(36) NOT NULL PRIMARY KEY,
    profile_id CHAR(36) NOT NULL,
    expires_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT fk_session_profile FOREIGN KEY (profile_id) REFERENCES profiles(id) ON DELETE CASCADE
);
