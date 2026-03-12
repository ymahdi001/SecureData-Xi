package fr.univ.pd2s.backend.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Unit tests for CryptoException. Tests both constructors: message-only and message+cause. */
class CryptoExceptionTest {

  // Constant for the exception message
  private static final String EXCEPTION_MESSAGE = "Encryption failed";

  // Constant for the exception cause
  private static final Throwable EXCEPTION_CAUSE = new RuntimeException("Root cause");

  /**
   * Test CryptoException with message only. Verifies that the exception is thrown and the message
   * is correct.
   */
  @Test
  void testCryptoExceptionWithMessage() {
    CryptoException exception =
        assertThrows(
            CryptoException.class,
            () -> {
              throw new CryptoException(EXCEPTION_MESSAGE);
            });

    assertEquals(EXCEPTION_MESSAGE, exception.getMessage(), "Exception message should match");
  }

  /**
   * Test CryptoException with message and cause. Verifies that the exception is thrown, the message
   * and cause are correct.
   */
  @Test
  void testCryptoExceptionWithMessageAndCause() {
    CryptoException exception =
        assertThrows(
            CryptoException.class,
            () -> {
              throw new CryptoException(EXCEPTION_MESSAGE, EXCEPTION_CAUSE);
            });

    assertEquals(EXCEPTION_MESSAGE, exception.getMessage(), "Exception message should match");
    assertEquals(
        EXCEPTION_CAUSE, exception.getCause(), "Exception cause should match the original");
  }
}
