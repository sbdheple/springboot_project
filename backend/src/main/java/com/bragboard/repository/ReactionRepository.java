package com.bragboard.repository;

import com.bragboard.entity.Reaction;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReactionRepository extends JpaRepository<Reaction, UUID> {
    List<Reaction> findAllByShoutoutId(UUID shoutoutId);
    Optional<Reaction> findByShoutoutIdAndUserIdAndType(UUID shoutoutId, UUID userId, String type);
    void deleteAllByShoutoutId(UUID shoutoutId);
}
