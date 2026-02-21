package fr.univ.pd2s.backend.model;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class EncryptionBatchRequestValidationTest {
  private static Validator validator;
  private static ValidatorFactory factory;

  @BeforeAll
  static void setupValidator() {
    factory = Validation.buildDefaultValidatorFactory();
    validator = factory.getValidator();
  }

  @Test
  void whenTagIsBlank_thenValidationFails() {
    EncryptionBatchRequest request =
        new EncryptionBatchRequest(
            List.of(Map.of("key1", "value1")), "" // tag empty
            );

    Set<ConstraintViolation<EncryptionBatchRequest>> violations = validator.validate(request);

    assertFalse(violations.isEmpty());

    ConstraintViolation<EncryptionBatchRequest> violation = violations.iterator().next();

    assertEquals("tag", violation.getPropertyPath().toString());
    assertEquals("{encryption.tag.notBlank}", violation.getMessage());
  }

  @Test
  void whenListIsEmpty_thenValidationFails() {
    EncryptionBatchRequest request =
        new EncryptionBatchRequest(
            List.of(), // empty list
            "TAG1");

    Set<ConstraintViolation<EncryptionBatchRequest>> violations = validator.validate(request);

    assertFalse(violations.isEmpty());

    assertTrue(
        violations.stream()
            .anyMatch(
                v ->
                    v.getPropertyPath().toString().equals("listNonEncryptedData")
                        && v.getMessage().equals("{encryption.list.notEmpty}")));

    violations.forEach(v -> System.out.println(v.getPropertyPath() + " : " + v.getMessage()));
  }

  @Test
  void whenAllValid_thenValidationPasses() {
    EncryptionBatchRequest request =
        new EncryptionBatchRequest(List.of(Map.of("key1", "value1")), "TAG1");

    Set<ConstraintViolation<EncryptionBatchRequest>> violations = validator.validate(request);

    assertTrue(violations.isEmpty());
  }

  @AfterAll
  static void closeValidatorFactory() {
    if (factory != null) {
      factory.close();
    }
  }
}
