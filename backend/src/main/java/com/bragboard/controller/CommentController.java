package com.bragboard.controller;

import com.bragboard.dto.CommentRequest;
import com.bragboard.dto.CommentResponse;
import com.bragboard.service.AuthService;
import com.bragboard.service.CommentService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/comments")
public class CommentController {
    private final AuthService auth;
    private final CommentService comments;

    public CommentController(AuthService auth, CommentService comments) {
        this.auth = auth;
        this.comments = comments;
    }

    @PutMapping("/{id}")
    public CommentResponse update(@RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable UUID id, @Valid @RequestBody CommentRequest request) {
        return comments.update(auth.requireProfile(authorization), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable UUID id) {
        comments.delete(auth.requireProfile(authorization), id);
    }
}
