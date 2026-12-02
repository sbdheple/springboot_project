package com.bragboard.repository;

import com.bragboard.entity.Comment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, UUID> {
    List<Comment> findAllByShoutoutIdOrderByCreatedAtAsc(UUID shoutoutId);
    Optional<Comment> findByIdAndShoutoutId(UUID id, UUID shoutoutId);
    void deleteAllByShoutoutId(UUID shoutoutId);
}
