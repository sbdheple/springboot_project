package com.bragboard.service;

import com.bragboard.entity.Profile;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ShoutoutPolicy {
    public String validateMessage(String message) {
        String normalized = message == null ? "" : message.trim();
        if (normalized.length() < 10 || normalized.length() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message must be between 10 and 1000 characters.");
        }
        return normalized;
    }

    public void validateRecipients(Profile sender, Collection<Profile> recipients, int requestedCount) {
        Set<UUID> recipientIds = new HashSet<>();
        for (Profile recipient : recipients) {
            if (!recipientIds.add(recipient.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Recipients must be unique.");
            }
            if (recipient.getId().equals(sender.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot tag yourself.");
            }
        }
        if (recipients.isEmpty() || recipients.size() != requestedCount) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more recipients were not found.");
        }
    }
}
