package com.bragboard.controller;

import com.bragboard.dto.CommentRequest;
import com.bragboard.dto.CommentResponse;
import com.bragboard.dto.ReactionRequest;
import com.bragboard.dto.ReactionResponse;
import com.bragboard.dto.ShoutoutRequest;
import com.bragboard.dto.ShoutoutResponse;
import com.bragboard.service.AuthService;
import com.bragboard.service.CommentService;
import com.bragboard.service.ReactionService;
import com.bragboard.service.ShoutoutService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shoutouts")
public class ShoutoutController {
    private final AuthService auth;
    private final ShoutoutService shoutouts;
    private final CommentService comments;
    private final ReactionService reactions;

    public ShoutoutController(AuthService auth, ShoutoutService shoutouts,
            CommentService comments, ReactionService reactions) {
        this.auth = auth;
        this.shoutouts = shoutouts;
        this.comments = comments;
        this.reactions = reactions;
    }

    @GetMapping
    public List<ShoutoutResponse> list(@RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String search) {
        auth.requireProfile(authorization);
        return shoutouts.list(department, search);
    }

    @GetMapping("/{id}")
    public ShoutoutResponse get(@RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable UUID id) {
        auth.requireProfile(authorization);
        return shoutouts.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShoutoutResponse create(@RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody ShoutoutRequest request) {
        return shoutouts.create(auth.requireProfile(authorization), request);
    }

    @PutMapping("/{id}")
    public ShoutoutResponse update(@RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable UUID id, @Valid @RequestBody ShoutoutRequest request) {
        return shoutouts.update(auth.requireProfile(authorization), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable UUID id) {
        shoutouts.delete(auth.requireProfile(authorization), id);
    }

    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse addComment(@RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable UUID id, @Valid @RequestBody CommentRequest request) {
        return comments.create(auth.requireProfile(authorization), id, request);
    }

    @PostMapping("/{id}/reactions")
    @ResponseStatus(HttpStatus.CREATED)
    public ReactionResponse addReaction(@RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable UUID id, @Valid @RequestBody ReactionRequest request) {
        return reactions.create(auth.requireProfile(authorization), id, request.type());
    }

    @DeleteMapping("/{id}/reactions/{type}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeReaction(@RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable UUID id, @PathVariable String type) {
        reactions.delete(auth.requireProfile(authorization), id, type);
    }
}
