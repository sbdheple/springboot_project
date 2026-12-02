package com.bragboard.service;

import com.bragboard.dto.CommentResponse;
import com.bragboard.dto.ProfileResponse;
import com.bragboard.dto.ReactionResponse;
import com.bragboard.dto.ShoutoutResponse;
import com.bragboard.entity.Comment;
import com.bragboard.entity.Profile;
import com.bragboard.entity.Reaction;
import com.bragboard.entity.Shoutout;
import com.bragboard.repository.CommentRepository;
import com.bragboard.repository.ReactionRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ResponseMapper {
    private final CommentRepository comments;
    private final ReactionRepository reactions;

    public ResponseMapper(CommentRepository comments, ReactionRepository reactions) {
        this.comments = comments;
        this.reactions = reactions;
    }

    public ProfileResponse toProfile(Profile profile) {
        return new ProfileResponse(profile.getId(), profile.getName(), profile.getEmail(),
                profile.getDepartment(), profile.getRole(), profile.getJoinedAt());
    }

    public ShoutoutResponse toShoutout(Shoutout shoutout) {
        List<CommentResponse> commentResponses = comments.findAllByShoutoutIdOrderByCreatedAtAsc(shoutout.getId())
                .stream().map(this::toComment).toList();
        List<ReactionResponse> reactionResponses = reactions.findAllByShoutoutId(shoutout.getId())
                .stream().map(this::toReaction).toList();
        return new ShoutoutResponse(shoutout.getId(), shoutout.getSender().getId(), shoutout.getMessage(),
                shoutout.getCreatedAt(), toProfile(shoutout.getSender()),
                shoutout.getRecipients().stream().sorted(Comparator.comparing(Profile::getName)).map(this::toProfile).toList(),
                commentResponses, reactionResponses);
    }

    public CommentResponse toComment(Comment comment) {
        return new CommentResponse(comment.getId(), comment.getShoutout().getId(), comment.getUser().getId(),
                comment.getParentComment() == null ? null : comment.getParentComment().getId(),
                comment.getContent(), comment.getCreatedAt(), toProfile(comment.getUser()));
    }

    public ReactionResponse toReaction(Reaction reaction) {
        return new ReactionResponse(reaction.getId(), reaction.getShoutout().getId(),
                reaction.getUser().getId(), reaction.getType());
    }
}
