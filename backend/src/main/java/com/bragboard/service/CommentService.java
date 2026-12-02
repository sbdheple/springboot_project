package com.bragboard.service;

import com.bragboard.dto.CommentRequest;
import com.bragboard.dto.CommentResponse;
import com.bragboard.entity.Comment;
import com.bragboard.entity.Profile;
import com.bragboard.entity.Shoutout;
import com.bragboard.repository.CommentRepository;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CommentService {
    private final CommentRepository comments;
    private final ShoutoutService shoutouts;
    private final ResponseMapper mapper;

    public CommentService(CommentRepository comments, ShoutoutService shoutouts, ResponseMapper mapper) {
        this.comments = comments;
        this.shoutouts = shoutouts;
        this.mapper = mapper;
    }

    @Transactional
    public CommentResponse create(Profile user, UUID shoutoutId, CommentRequest request) {
        Shoutout shoutout = shoutouts.findEntity(shoutoutId);
        Comment parent = null;
        if (request.parentCommentId() != null) {
            parent = comments.findByIdAndShoutoutId(request.parentCommentId(), shoutoutId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parent comment not found."));
            if (parent.getParentComment() != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Replies can only be one level deep.");
            }
        }
        Comment comment = comments.save(new Comment(shoutout, user, parent, request.content().trim()));
        return mapper.toComment(comment);
    }

    @Transactional
    public CommentResponse update(Profile actor, UUID id, CommentRequest request) {
        Comment comment = comments.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found."));
        requireOwnerOrAdmin(actor, comment);
        comment.setContent(request.content().trim());
        return mapper.toComment(comments.save(comment));
    }

    @Transactional
    public void delete(Profile actor, UUID id) {
        Comment comment = comments.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found."));
        requireOwnerOrAdmin(actor, comment);
        comments.delete(comment);
    }

    private void requireOwnerOrAdmin(Profile actor, Comment comment) {
        if (!actor.getId().equals(comment.getUser().getId()) && !"admin".equals(actor.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the author or an admin can change this comment.");
        }
    }
}
