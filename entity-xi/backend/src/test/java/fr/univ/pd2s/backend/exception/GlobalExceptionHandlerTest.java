package fr.univ.pd2s.backend.exception;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import fr.univ.pd2s.backend.model.ApiError;
import fr.univ.pd2s.common_auth.exception.InvalidTokenException;
import fr.univ.pd2s.common_auth.exception.TokenExpiredException;
import fr.univ.pd2s.common_auth.exception.UsernameAlreadyExistsException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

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

  @Test
  void testHandleUsernameAlreadyExists() {
    UsernameAlreadyExistsException ex =
        new UsernameAlreadyExistsException("Username already exists");

    ResponseEntity<ApiError> response =
        exceptionHandler.handleUsernameAlreadyExists(ex, mockRequest);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    ApiError body = response.getBody();
    assertNotNull(body);

    assertEquals("USERNAME_DUPLICATE", body.error());
    assertEquals(ex.getMessage(), body.message());
    assertEquals("/api/test", body.path());
    assertNotNull(body.traceId());
  }

  @Test
  void testHandleUserNotFound() {
    UsernameNotFoundException ex = new UsernameNotFoundException("User not found");

    ResponseEntity<ApiError> response = exceptionHandler.handleUserNotFound(ex, mockRequest);

    assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    ApiError body = response.getBody();
    assertNotNull(body);

    assertEquals("AUTH_ERROR", body.error());
    assertEquals("Invalid username or password", body.message());
    assertEquals("/api/test", body.path());
    assertNotNull(body.traceId());
  }

  @Test
  void testHandleInvalidTokenException() {
    InvalidTokenException ex = new InvalidTokenException("Invalid token");

    ResponseEntity<ApiError> response =
        exceptionHandler.handleInvalidTokenException(ex, mockRequest);

    assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    ApiError body = response.getBody();
    assertNotNull(body);

    assertEquals("INVALID_TOKEN", body.error());
    assertEquals("Token is invalid", body.message());
    assertEquals("/api/test", body.path());
    assertNotNull(body.traceId());
  }

  @Test
  void testHandleTokenExpiredException() {
    TokenExpiredException ex = new TokenExpiredException("Token expired");

    ResponseEntity<ApiError> response =
        exceptionHandler.handleTokenExpiredException(ex, mockRequest);

    assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    ApiError body = response.getBody();
    assertNotNull(body);

    assertEquals("EXPIRED_TOKEN", body.error());
    assertEquals("Token has expired", body.message());
    assertEquals("/api/test", body.path());
    assertNotNull(body.traceId());
  }
}
