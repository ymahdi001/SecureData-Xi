package fr.univ.pd2s.backend.exception;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import fr.univ.pd2s.backend.model.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Unit tests for GlobalExceptionHandler using Java records. Tests CryptoException, generic
 * Exception, and ConfigurationException.
 */
class GlobalExceptionHandlerTest {

  private GlobalExceptionHandler exceptionHandler;
  private HttpServletRequest mockRequest;

  private static final String CRYPTO_ERROR_CODE = "CRYPTO_ERROR";
  private static final String GENERIC_ERROR_CODE = "UNEXPECTED_ERROR";
  private static final String CONFIG_ERROR_CODE = "CONFIG_ERROR";

  @BeforeEach
  void setUp() {
    exceptionHandler = new GlobalExceptionHandler();

    // Mock HttpServletRequest to simulate request context
    mockRequest = mock(HttpServletRequest.class);
    when(mockRequest.getMethod()).thenReturn("POST");
    when(mockRequest.getRequestURI()).thenReturn("/api/test");
  }

  @Test
  void testHandleCryptoException() {
    CryptoException ex = new CryptoException("Crypto failed");

    ResponseEntity<ApiError> response = exceptionHandler.handleCryptoException(ex, mockRequest);

    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    ApiError body = response.getBody();
    assertNotNull(body);

    // Use record accessors instead of getCode/getPath/getTraceId
    assertEquals(CRYPTO_ERROR_CODE, body.error());
    assertEquals("Internal cryptographic error", body.message());
    assertEquals("/api/test", body.path());
    assertNotNull(body.traceId());
  }

  @Test
  void testHandleGenericException() {
    Exception ex = new Exception("Something went wrong");

    ResponseEntity<ApiError> response = exceptionHandler.handleGenericException(ex, mockRequest);

    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    ApiError body = response.getBody();
    assertNotNull(body);

    assertEquals(GENERIC_ERROR_CODE, body.error());
    assertEquals("Unexpected server error", body.message());
    assertEquals("/api/test", body.path());
    assertNotNull(body.traceId());
  }

  @Test
  void testHandleConfigurationException() {
    ConfigurationException ex = new ConfigurationException("Configuration invalid");

    ResponseEntity<ApiError> response =
        exceptionHandler.handleConfigurationException(ex, mockRequest);

    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    ApiError body = response.getBody();
    assertNotNull(body);

    assertEquals(CONFIG_ERROR_CODE, body.error());
    assertEquals("Configuration invalid", body.message());
    assertEquals("/api/test", body.path());
    assertNotNull(body.traceId());
  }
}
