package fr.univ.pd2s.backend.model;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for validating UserRequest using Jakarta Bean Validation.
 * Checks required fields and password constraints.
 */
public class UserRequestValidationTest {

    private static Validator validator;
    private static ValidatorFactory factory;

    @BeforeAll
    static void setupValidator() {
        // Create Validator instance
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void whenUsernameIsBlank_thenValidationFails() {
        // Arrange: blank username
        UserRequest request = new UserRequest("", "password123");

        // Act: validate request
        Set<ConstraintViolation<UserRequest>> violations = validator.validate(request);

        // Assert: violation should exist for username
        assertFalse(violations.isEmpty());
        ConstraintViolation<UserRequest> violation = violations.iterator().next();
        assertEquals("username", violation.getPropertyPath().toString());
        assertEquals("{user.username.notEmpty}", violation.getMessage());
    }

    @Test
    void whenPasswordIsBlank_thenValidationFails() {
        // Arrange: blank password
        UserRequest request = new UserRequest("john_doe", "");

        // Act: validate request
        Set<ConstraintViolation<UserRequest>> violations = validator.validate(request);

        // Assert: violation exists for password
        assertFalse(violations.isEmpty());
        assertTrue(
                violations.stream()
                        .anyMatch(
                                v -> v.getPropertyPath().toString().equals("password")
                                        && v.getMessage().equals("{user.password.notEmpty}")));
    }

    @Test
    void whenPasswordTooShort_thenValidationFails() {
        // Arrange: password shorter than allowed size
        UserRequest request = new UserRequest("john_doe", "123");

        // Act: validate request
        Set<ConstraintViolation<UserRequest>> violations = validator.validate(request);

        // Assert: violation exists for password size
        assertFalse(violations.isEmpty());
        assertTrue(
                violations.stream()
                        .anyMatch(
                                v -> v.getPropertyPath().toString().equals("password")
                                        && v.getMessage().equals("{user.password.size}")));
    }

    @Test
    void whenAllValid_thenValidationPasses() {
        // Arrange: valid username and password
        UserRequest request = new UserRequest("john_doe", "password123");

        // Act: validate request
        Set<ConstraintViolation<UserRequest>> violations = validator.validate(request);

        // Assert: no violations
        assertTrue(violations.isEmpty());
    }

    @AfterAll
    static void closeValidatorFactory() {
        if (factory != null) {
            factory.close();
        }
    }
}