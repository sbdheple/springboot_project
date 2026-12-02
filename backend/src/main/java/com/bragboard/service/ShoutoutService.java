package com.bragboard.service;

import com.bragboard.dto.ShoutoutRequest;
import com.bragboard.dto.ShoutoutResponse;
import com.bragboard.entity.Profile;
import com.bragboard.entity.Shoutout;
import com.bragboard.repository.CommentRepository;
import com.bragboard.repository.ProfileRepository;
import com.bragboard.repository.ReactionRepository;
import com.bragboard.repository.ShoutoutRepository;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ShoutoutService {
    private final ShoutoutRepository shoutouts;
    private final ProfileRepository profiles;
    private final CommentRepository comments;
    private final ReactionRepository reactions;
    private final ResponseMapper mapper;
    private final ShoutoutPolicy policy;

    public ShoutoutService(ShoutoutRepository shoutouts, ProfileRepository profiles,
            CommentRepository comments, ReactionRepository reactions, ResponseMapper mapper, ShoutoutPolicy policy) {
        this.shoutouts = shoutouts;
        this.profiles = profiles;
        this.comments = comments;
        this.reactions = reactions;
        this.mapper = mapper;
        this.policy = policy;
    }

    @Transactional(readOnly = true)
    public List<ShoutoutResponse> list(String department, String search) {
        String query = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        return shoutouts.findAllByOrderByCreatedAtDesc().stream()
                .filter(post -> department == null || department.isBlank()
                        || post.getSender().getDepartment().equalsIgnoreCase(department)
                        || post.getRecipients().stream().anyMatch(person -> person.getDepartment().equalsIgnoreCase(department)))
                .filter(post -> query.isBlank() || post.getMessage().toLowerCase(Locale.ROOT).contains(query)
                        || post.getSender().getName().toLowerCase(Locale.ROOT).contains(query)
                        || post.getRecipients().stream().anyMatch(person -> person.getName().toLowerCase(Locale.ROOT).contains(query)))
                .map(mapper::toShoutout).toList();
    }

    @Transactional(readOnly = true)
    public ShoutoutResponse get(UUID id) {
        return mapper.toShoutout(findEntity(id));
    }

    @Transactional
    public ShoutoutResponse create(Profile sender, ShoutoutRequest request) {
        String message = policy.validateMessage(request.message());
        List<UUID> requestedIds = request.recipientIds();
        if (requestedIds.size() != requestedIds.stream().distinct().count()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Recipients must be unique.");
        }
        Set<Profile> recipients = profiles.findAllById(requestedIds).stream().collect(Collectors.toSet());
        policy.validateRecipients(sender, recipients, requestedIds.size());
        return mapper.toShoutout(shoutouts.save(new Shoutout(sender, message, recipients)));
    }

    @Transactional
    public ShoutoutResponse update(Profile actor, UUID id, ShoutoutRequest request) {
        Shoutout shoutout = findEntity(id);
        requireOwnerOrAdmin(actor, shoutout);
        List<UUID> requestedIds = request.recipientIds();
        if (requestedIds.size() != requestedIds.stream().distinct().count()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Recipients must be unique.");
        }
        Set<Profile> recipients = profiles.findAllById(requestedIds).stream().collect(Collectors.toSet());
        policy.validateRecipients(shoutout.getSender(), recipients, requestedIds.size());
        shoutout.update(policy.validateMessage(request.message()), recipients);
        return mapper.toShoutout(shoutouts.save(shoutout));
    }

    @Transactional
    public void delete(Profile actor, UUID id) {
        Shoutout shoutout = findEntity(id);
        requireOwnerOrAdmin(actor, shoutout);
        comments.deleteAllByShoutoutId(id);
        reactions.deleteAllByShoutoutId(id);
        shoutouts.delete(shoutout);
    }

    @Transactional(readOnly = true)
    public Shoutout findEntity(UUID id) {
        return shoutouts.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shout-out not found."));
    }

    public void requireOwnerOrAdmin(Profile actor, Shoutout shoutout) {
        if (!actor.getId().equals(shoutout.getSender().getId()) && !"admin".equals(actor.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the author or an admin can change this shout-out.");
        }
    }
}
