package fr.pd2s.backend.exception;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class ErrorCodeTest {

  @Test
  void testEnumValues() {
    List<ErrorCode> codes = Arrays.asList(ErrorCode.values());

    for (ErrorCode code : codes) {
      assertNotNull(code.getStatus(), "HttpStatus should not be null for " + code.name());
      assertNotNull(
          code.getDefaultMessage(), "Default message should not be null for " + code.name());

      // Check that BAD_REQUEST and UNAUTHORIZED codes are consistent
      if (code == ErrorCode.AUTH_ERROR
          || code == ErrorCode.INVALID_TOKEN
          || code == ErrorCode.EXPIRED_TOKEN) {
        assertEquals(HttpStatus.UNAUTHORIZED, code.getStatus());
      }
      if (code == ErrorCode.VALIDATION_ERROR
          || code == ErrorCode.MALFORMED_JSON
          || code == ErrorCode.USERNAME_DUPLICATE) {
        assertEquals(HttpStatus.BAD_REQUEST, code.getStatus());
      }
    }
  }
}
