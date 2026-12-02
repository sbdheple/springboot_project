package com.bragboard.controller;

import com.bragboard.dto.WorkspaceResponse;
import com.bragboard.service.AuthService;
import com.bragboard.service.WorkspaceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workspace")
public class WorkspaceController {
    private final AuthService auth;
    private final WorkspaceService workspace;

    public WorkspaceController(AuthService auth, WorkspaceService workspace) {
        this.auth = auth;
        this.workspace = workspace;
    }

    @GetMapping
    public WorkspaceResponse get(@RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String search) {
        return workspace.get(auth.requireProfile(authorization), department, search);
    }
}
