package com.bragboard.repository;

import com.bragboard.entity.Shoutout;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShoutoutRepository extends JpaRepository<Shoutout, UUID> {
    List<Shoutout> findAllByOrderByCreatedAtDesc();
    long countByCreatedAtAfter(java.time.Instant after);
}
