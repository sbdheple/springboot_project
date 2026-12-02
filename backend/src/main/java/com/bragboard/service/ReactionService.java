package com.bragboard.service;

import com.bragboard.dto.ReactionResponse;
import com.bragboard.entity.Profile;
import com.bragboard.entity.Reaction;
import com.bragboard.repository.ReactionRepository;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReactionService {
    private static final java.util.Set<String> ALLOWED_TYPES = java.util.Set.of("like", "clap", "star");
    private final ReactionRepository reactions;
    private final ShoutoutService shoutouts;
    private final ResponseMapper mapper;

    public ReactionService(ReactionRepository reactions, ShoutoutService shoutouts, ResponseMapper mapper) {
        this.reactions = reactions;
        this.shoutouts = shoutouts;
        this.mapper = mapper;
    }

    @Transactional
    public ReactionResponse create(Profile user, UUID shoutoutId, String type) {
        String normalizedType = type.toLowerCase(Locale.ROOT);
        if (!ALLOWED_TYPES.contains(normalizedType)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reaction type must be like, clap, or star.");
        }
        var shoutout = shoutouts.findEntity(shoutoutId);
        if (reactions.findByShoutoutIdAndUserIdAndType(shoutoutId, user.getId(), normalizedType).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You have already added this reaction.");
        }
        return mapper.toReaction(reactions.save(new Reaction(shoutout, user, normalizedType)));
    }

    @Transactional
    public void delete(Profile user, UUID shoutoutId, String type) {
        Reaction reaction = reactions.findByShoutoutIdAndUserIdAndType(shoutoutId, user.getId(), type.toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reaction not found."));
        reactions.delete(reaction);
    }
}
