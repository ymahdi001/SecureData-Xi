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
 * Unit tests for validating UserRequest using Jakarta Bean Validation. Checks required fields and
 * password constraints.
 */
public class UserRequestValidationTest {

  // =======================
  // Constants for validation
  // =======================
  private static final String USERNAME_FIELD = "username";
  private static final String PASSWORD_FIELD = "password";
  private static final String USERNAME_NOT_EMPTY_MSG = "{user.username.notEmpty}";
  private static final String PASSWORD_NOT_EMPTY_MSG = "{user.password.notEmpty}";
  private static final String PASSWORD_SIZE_MSG = "{user.password.size}";
  private static final String VALID_USERNAME = "john_doe";
  private static final String VALID_PASSWORD = "password123";
  private static final String SHORT_PASSWORD = "123";
  private static final String BLANK_PASSWORD = "";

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
    UserRequest request = new UserRequest(BLANK_PASSWORD, VALID_PASSWORD);

    Set<ConstraintViolation<UserRequest>> violations = validator.validate(request);

    assertFalse(violations.isEmpty());
    assertTrue(
        violations.stream()
            .anyMatch(
                v ->
                    v.getPropertyPath().toString().equals(USERNAME_FIELD)
                        && v.getMessage().equals(USERNAME_NOT_EMPTY_MSG)));
  }

  @Test
  void whenPasswordIsBlank_thenValidationFails() {
    UserRequest request = new UserRequest(VALID_USERNAME, BLANK_PASSWORD);

    Set<ConstraintViolation<UserRequest>> violations = validator.validate(request);

    assertFalse(violations.isEmpty());
    assertTrue(
        violations.stream()
            .anyMatch(
                v ->
                    v.getPropertyPath().toString().equals(PASSWORD_FIELD)
                        && v.getMessage().equals(PASSWORD_NOT_EMPTY_MSG)));
  }

  @Test
  void whenPasswordTooShort_thenValidationFails() {
    UserRequest request = new UserRequest(VALID_USERNAME, SHORT_PASSWORD);

    Set<ConstraintViolation<UserRequest>> violations = validator.validate(request);

    assertFalse(violations.isEmpty());
    assertTrue(
        violations.stream()
            .anyMatch(
                v ->
                    v.getPropertyPath().toString().equals(PASSWORD_FIELD)
                        && v.getMessage().equals(PASSWORD_SIZE_MSG)));
  }

  @Test
  void whenAllValid_thenValidationPasses() {
    UserRequest request = new UserRequest(VALID_USERNAME, VALID_PASSWORD);

    Set<ConstraintViolation<UserRequest>> violations = validator.validate(request);

    assertTrue(violations.isEmpty());
  }

  @AfterAll
  static void closeValidatorFactory() {
    if (factory != null) {
      factory.close();
    }
  }
}
