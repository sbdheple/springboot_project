package com.bragboard.service;

import com.bragboard.dto.ProfileResponse;
import com.bragboard.dto.ProfileUpdateRequest;
import com.bragboard.entity.Profile;
import com.bragboard.repository.ProfileRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {
    private final ProfileRepository profiles;
    private final ResponseMapper mapper;

    public ProfileService(ProfileRepository profiles, ResponseMapper mapper) {
        this.profiles = profiles;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<ProfileResponse> list() {
        return profiles.findAll().stream().sorted(java.util.Comparator.comparing(Profile::getName))
                .map(mapper::toProfile).toList();
    }

    @Transactional
    public ProfileResponse update(Profile profile, ProfileUpdateRequest request) {
        profile.update(request.name().trim(), request.department().trim());
        return mapper.toProfile(profiles.save(profile));
    }
}
