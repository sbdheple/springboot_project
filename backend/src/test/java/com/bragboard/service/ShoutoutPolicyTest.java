package com.bragboard.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bragboard.entity.Profile;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class ShoutoutPolicyTest {
    private final ShoutoutPolicy policy = new ShoutoutPolicy();

    @Test
    // Verifies the inclusive minimum-length message boundary and whitespace normalization.
    void validateMessage_minimumLengthMessage_returnsTrimmedMessage() {
        assertEquals("1234567890", policy.validateMessage("  1234567890  "));
    }

    @Test
    // Verifies the inclusive maximum-length message boundary is accepted.
    void validateMessage_maximumLengthMessage_returnsMessage() {
        String message = "x".repeat(1000);

        assertEquals(message, policy.validateMessage(message));
    }

    @Test
    // Verifies null and out-of-range messages return HTTP 400.
    void validateMessage_nullOrOutOfRange_throwsBadRequest() {
        ResponseStatusException tooShort = assertThrows(ResponseStatusException.class,
                () -> policy.validateMessage("123456789"));
        ResponseStatusException tooLong = assertThrows(ResponseStatusException.class,
                () -> policy.validateMessage("x".repeat(1001)));
        ResponseStatusException nullMessage = assertThrows(ResponseStatusException.class,
                () -> policy.validateMessage(null));

        assertEquals(HttpStatus.BAD_REQUEST, tooShort.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, tooLong.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, nullMessage.getStatusCode());
    }

    @Test
    // Verifies one or more distinct non-sender recipients are accepted.
    void validateRecipients_distinctRecipients_succeeds() {
        Profile sender = profile(UUID.randomUUID(), "Sender", "sender@example.com");
        Profile first = profile(UUID.randomUUID(), "First", "first@example.com");
        Profile second = profile(UUID.randomUUID(), "Second", "second@example.com");

        policy.validateRecipients(sender, List.of(first), 1);
        policy.validateRecipients(sender, List.of(first, second), 2);
    }

    @Test
    // Verifies the sender cannot be included as a recipient.
    void validateRecipients_senderIncluded_throwsBadRequest() {
        Profile sender = profile(UUID.randomUUID(), "Sender", "sender@example.com");

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> policy.validateRecipients(sender, List.of(sender), 1));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    // Verifies an empty list or a requested count larger than the found recipients returns not found.
    void validateRecipients_emptyOrMissingRecipient_throwsNotFound() {
        Profile sender = profile(UUID.randomUUID(), "Sender", "sender@example.com");
        Profile recipient = profile(UUID.randomUUID(), "Recipient", "recipient@example.com");

        ResponseStatusException empty = assertThrows(ResponseStatusException.class,
                () -> policy.validateRecipients(sender, List.of(), 0));
        ResponseStatusException missing = assertThrows(ResponseStatusException.class,
                () -> policy.validateRecipients(sender, List.of(recipient), 2));

        assertEquals(HttpStatus.NOT_FOUND, empty.getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, missing.getStatusCode());
    }

    @Test
    // Verifies duplicate profile IDs are rejected even when represented by separate objects.
    void validateRecipients_duplicateProfileIds_throwsBadRequest() {
        Profile sender = profile(UUID.randomUUID(), "Sender", "sender@example.com");
        UUID recipientId = UUID.randomUUID();
        Profile firstCopy = profile(recipientId, "Recipient", "recipient@example.com");
        Profile secondCopy = profile(recipientId, "Recipient", "recipient@example.com");

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> policy.validateRecipients(sender, List.of(firstCopy, secondCopy), 2));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    private Profile profile(UUID id, String name, String email) {
        return new Profile(id, name, email, "Engineering", "employee", Instant.now(), "hash");
    }
}
