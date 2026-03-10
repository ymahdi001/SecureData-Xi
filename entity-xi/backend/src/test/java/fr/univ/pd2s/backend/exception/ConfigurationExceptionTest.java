package fr.univ.pd2s.backend.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ConfigurationExceptionTest {

  // Constant for the expected message
  private static final String EXCEPTION_MESSAGE = "Invalid configuration";

  @Test
  void testConfigurationExceptionMessage() {
    // We test that the exception is raised with the correct message
    ConfigurationException exception =
        assertThrows(
            ConfigurationException.class,
            () -> {
              throw new ConfigurationException(EXCEPTION_MESSAGE);
            });

    assertEquals(EXCEPTION_MESSAGE, exception.getMessage());
  }
}
