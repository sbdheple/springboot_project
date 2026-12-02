package com.bragboard.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bragboard.dto.LoginRequest;
import com.bragboard.dto.SignUpRequest;
import com.bragboard.dto.ShoutoutRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class RequestValidationTest {
    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void createValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @Test
    // Verifies valid signup details including the minimum password length satisfy bean constraints.
    void signup_validFieldsAndMinimumPassword_haveNoViolations() {
        SignUpRequest request = new SignUpRequest(
                "Test User", "Engineering", "test@example.com", "abc123");

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    // Verifies the inclusive maximum signup password length is accepted.
    void signup_maximumPasswordLength_hasNoViolations() {
        SignUpRequest request = new SignUpRequest(
                "Test User", "Engineering", "test@example.com", "a".repeat(72));

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    // Verifies required signup fields reject empty values.
    void signup_blankRequiredFields_reportsViolations() {
        SignUpRequest request = new SignUpRequest("", "", "", "");

        Set<String> fields = validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());

        assertEquals(Set.of("name", "department", "email", "password"), fields);
    }

    @Test
    // Verifies malformed signup email is rejected.
    void signup_malformedEmail_reportsEmailViolation() {
        SignUpRequest request = new SignUpRequest(
                "Test User", "Engineering", "not-an-email", "valid-pass");

        assertTrue(validator.validate(request).stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("email")));
    }

    @Test
    // Verifies signup password values below and above the allowed length are rejected.
    void signup_passwordOutsideLengthBounds_reportsPasswordViolation() {
        SignUpRequest tooShort = new SignUpRequest(
                "Test User", "Engineering", "test@example.com", "abc12");
        SignUpRequest tooLong = new SignUpRequest(
                "Test User", "Engineering", "test@example.com", "a".repeat(73));

        assertTrue(hasViolation(tooShort, "password"));
        assertTrue(hasViolation(tooLong, "password"));
    }

    @Test
    // Verifies valid login credentials satisfy the request constraints.
    void login_validEmailAndPassword_haveNoViolations() {
        LoginRequest request = new LoginRequest("test@example.com", "valid-pass");

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    // Verifies malformed email and a short password are rejected for login.
    void login_invalidEmailAndShortPassword_reportsViolations() {
        LoginRequest request = new LoginRequest("invalid-email", "123");

        Set<String> fields = validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());

        assertEquals(Set.of("email", "password"), fields);
    }

    @Test
    // Verifies the shout-out request requires a valid-length message and at least one recipient.
    void shoutout_missingRequiredInput_reportsViolations() {
        ShoutoutRequest request = new ShoutoutRequest("short", java.util.List.of());

        Set<String> fields = validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());

        assertEquals(Set.of("message", "recipientIds"), fields);
    }

    private boolean hasViolation(Object request, String field) {
        return validator.validate(request).stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals(field));
    }
}
