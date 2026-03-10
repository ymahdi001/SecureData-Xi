package fr.pd2s.backend.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import fr.pd2s.backend.model.ApiError;
import fr.univ.pd2s.common_auth.exception.*;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

class GlobalExceptionHandlerTest {

  private GlobalExceptionHandler handler;
  private HttpServletRequest request;

  @BeforeEach
  void setUp() {
    handler = new GlobalExceptionHandler();
    request = Mockito.mock(HttpServletRequest.class);
    Mockito.when(request.getMethod()).thenReturn("GET");
    Mockito.when(request.getRequestURI()).thenReturn("/test");
  }

  @Test
  void testHandleGenericException() {
    Exception ex = new Exception("Generic error");
    ApiError response = handler.handleGenericException(ex, request).getBody();

    assertEquals(ErrorCode.UNEXPECTED_ERROR.getStatus().value(), response.status());
    assertEquals(ErrorCode.UNEXPECTED_ERROR.name(), response.error());
    assertEquals(ErrorCode.UNEXPECTED_ERROR.getDefaultMessage(), response.message());
    assertEquals("/test", response.path());
  }

  @Test
  void testHandleRestClientException() {
    RestClientException ex = new RestClientException("Remote error");
    ApiError response = handler.handleRestClientException(ex, request).getBody();

    assertEquals(ErrorCode.REMOTE_SERVICE_ERROR.getStatus().value(), response.status());
    assertEquals(ErrorCode.REMOTE_SERVICE_ERROR.name(), response.error());
  }

  @Test
  void testHandleUsernameNotFound() {
    UsernameNotFoundException ex = new UsernameNotFoundException("User not found");
    ApiError response = handler.handleUserNotFound(ex, request).getBody();

    assertEquals(ErrorCode.AUTH_ERROR.getStatus().value(), response.status());
    assertEquals(ErrorCode.AUTH_ERROR, ErrorCode.valueOf(response.error()));
  }

  @Test
  void testHandleInvalidTokenException() {
    InvalidTokenException ex = new InvalidTokenException("Invalid token");
    ApiError response = handler.handleInvalidTokenException(ex, request).getBody();

    assertEquals(ErrorCode.INVALID_TOKEN.getStatus().value(), response.status());
    assertEquals(ErrorCode.INVALID_TOKEN, ErrorCode.valueOf(response.error()));
  }

  @Test
  void testHandleTokenExpiredException() {
    TokenExpiredException ex = new TokenExpiredException("Token expired");
    ApiError response = handler.handleTokenExpiredException(ex, request).getBody();

    assertEquals(ErrorCode.EXPIRED_TOKEN.getStatus().value(), response.status());
    assertEquals(ErrorCode.EXPIRED_TOKEN, ErrorCode.valueOf(response.error()));
  }

  @Test
  void testHandleUsernameAlreadyExistsException() {
    UsernameAlreadyExistsException ex = new UsernameAlreadyExistsException("Username exists");
    ApiError response = handler.handleUsernameAlreadyExists(ex, request).getBody();

    assertEquals(ErrorCode.USERNAME_DUPLICATE.getStatus().value(), response.status());
    assertEquals(ErrorCode.USERNAME_DUPLICATE, ErrorCode.valueOf(response.error()));
    assert (response.message().contains("Username exists"));
  }

  @Test
  void testHandleBadCredentialsException() {
    BadCredentialsException ex = new BadCredentialsException("Bad credentials");
    ApiError response = handler.handleBadCredentials(ex, request).getBody();

    assertEquals(ErrorCode.AUTH_ERROR.getStatus().value(), response.status());
    assertEquals(ErrorCode.AUTH_ERROR, ErrorCode.valueOf(response.error()));
  }

  @Test
  void testHandleResponseStatusException() {
    ResponseStatusException ex =
        new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Not found");
    ApiError response = handler.handleStatusException(ex, request).getBody();

    assertEquals(ErrorCode.UNEXPECTED_ERROR.getStatus().value(), response.status());
    assertEquals(ErrorCode.UNEXPECTED_ERROR, ErrorCode.valueOf(response.error()));
  }
}
