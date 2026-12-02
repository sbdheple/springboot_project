package com.bragboard.service;

import com.bragboard.dto.WorkspaceResponse;
import com.bragboard.entity.Profile;
import com.bragboard.repository.ProfileRepository;
import java.util.Comparator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkspaceService {
    private final ProfileRepository profiles;
    private final ShoutoutService shoutouts;
    private final ResponseMapper mapper;

    public WorkspaceService(ProfileRepository profiles, ShoutoutService shoutouts, ResponseMapper mapper) {
        this.profiles = profiles;
        this.shoutouts = shoutouts;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public WorkspaceResponse get(Profile currentUser, String department, String search) {
        return new WorkspaceResponse(mapper.toProfile(currentUser),
                profiles.findAll().stream().sorted(Comparator.comparing(Profile::getName)).map(mapper::toProfile).toList(),
                shoutouts.list(department, search));
    }
}
