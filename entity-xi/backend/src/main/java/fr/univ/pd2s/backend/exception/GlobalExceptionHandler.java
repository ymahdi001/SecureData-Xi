package fr.univ.pd2s.backend.exception;

import fr.univ.pd2s.backend.model.ApiError;
import fr.univ.pd2s.common_auth.exception.InvalidTokenException;
import fr.univ.pd2s.common_auth.exception.TokenExpiredException;
import fr.univ.pd2s.common_auth.exception.UsernameAlreadyExistsException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

/**
 * Centralized REST exception handler. Handles Crypto, Validation, JSON parsing and generic
 * exceptions.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
  @Autowired private MessageSource messageSource;

  @ExceptionHandler(CryptoException.class)
  public ResponseEntity<ApiError> handleCryptoException(
      CryptoException ex, HttpServletRequest request) {

    String traceId = generateTraceId();

    log.error(
        "CRYPTO_ERROR [{} {}] traceId={}: {}",
        request.getMethod(),
        request.getRequestURI(),
        traceId,
        ex.getMessage(),
        ex);

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(
            buildApiError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "CRYPTO_ERROR",
                "Internal cryptographic error",
                request.getRequestURI(),
                traceId));
  }

  //  Catch-all generic exceptions
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiError> handleGenericException(Exception ex, HttpServletRequest request) {

    String traceId = generateTraceId();

    log.error(
        "UNEXPECTED_ERROR [{} {}] traceId={}: {}",
        request.getMethod(),
        request.getRequestURI(),
        traceId,
        ex.getMessage(),
        ex);

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(
            buildApiError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "UNEXPECTED_ERROR",
                "Unexpected server error",
                request.getRequestURI(),
                traceId));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiError> handleValidationException(
      MethodArgumentNotValidException ex, HttpServletRequest request) {

    String traceId = generateTraceId();

    String errors =
        ex.getBindingResult().getFieldErrors().stream()
            .map(
                fe ->
                    fe.getField()
                        + ": "
                        + messageSource.getMessage(fe, LocaleContextHolder.getLocale()))
            .collect(Collectors.joining("; "));

    log.warn(
        "VALIDATION_ERROR [{} {}] traceId={}: {}",
        request.getMethod(),
        request.getRequestURI(),
        traceId,
        errors);

    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(
            buildApiError(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                errors,
                request.getRequestURI(),
                traceId));
  }

  @ExceptionHandler(HandlerMethodValidationException.class)
  public ResponseEntity<ApiError> handleHandlerMethodValidationException(
      HandlerMethodValidationException ex, HttpServletRequest request) {

    String traceId = generateTraceId();
    String message = "Validation failure: " + ex.getReason();

    log.warn(
        "VALIDATION_ERROR [{} {}] traceId={}: {}",
        request.getMethod(),
        request.getRequestURI(),
        traceId,
        message);

    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(
            buildApiError(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                message,
                request.getRequestURI(),
                traceId));
  }

  // JSON parsing / malformed requests
  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ApiError> handleJsonParseException(
      HttpMessageNotReadableException ex, HttpServletRequest request) {

    String traceId = generateTraceId();
    log.warn(
        "MALFORMED_JSON [{} {}] traceId={}: {}",
        request.getMethod(),
        request.getRequestURI(),
        traceId,
        ex.getMostSpecificCause().getMessage(), // specific cause for debugging
        ex);

    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(
            buildApiError(
                HttpStatus.BAD_REQUEST,
                "MALFORMED_JSON",
                "Malformed JSON request",
                request.getRequestURI(),
                traceId));
  }

  @ExceptionHandler(UsernameNotFoundException.class)
  public ResponseEntity<ApiError> handleUserNotFound(
      UsernameNotFoundException ex, HttpServletRequest request) {

    String traceId = generateTraceId();

    log.warn(
        "AUTH_ERROR [{} {}] traceId={}: {}",
        request.getMethod(),
        request.getRequestURI(),
        traceId,
        ex.getMessage());

    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body(
            buildApiError(
                HttpStatus.UNAUTHORIZED,
                "AUTH_ERROR",
                "Invalid username or password",
                request.getRequestURI(),
                traceId));
  }

  // --- Invalid JWT token ---
  @ExceptionHandler(InvalidTokenException.class)
  public ResponseEntity<ApiError> handleInvalidTokenException(
      InvalidTokenException ex, HttpServletRequest request) {

    String traceId = generateTraceId();

    log.warn(
        "INVALID_TOKEN [{} {}] traceId={}: {}",
        request.getMethod(),
        request.getRequestURI(),
        traceId,
        ex.getMessage());

    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body(
            buildApiError(
                HttpStatus.UNAUTHORIZED,
                "INVALID_TOKEN",
                "Token is invalid",
                request.getRequestURI(),
                traceId));
  }

  // --- Expired JWT token ---
  @ExceptionHandler(TokenExpiredException.class)
  public ResponseEntity<ApiError> handleTokenExpiredException(
      TokenExpiredException ex, HttpServletRequest request) {

    String traceId = generateTraceId();

    log.warn(
        "EXPIRED_TOKEN [{} {}] traceId={}: {}",
        request.getMethod(),
        request.getRequestURI(),
        traceId,
        ex.getMessage());

    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body(
            buildApiError(
                HttpStatus.UNAUTHORIZED,
                "EXPIRED_TOKEN",
                "Token has expired",
                request.getRequestURI(),
                traceId));
  }

  @ExceptionHandler(UsernameAlreadyExistsException.class)
  public ResponseEntity<ApiError> handleUsernameAlreadyExists(
      UsernameAlreadyExistsException ex, HttpServletRequest request) {

    String traceId = generateTraceId();
    log.warn(
        "USERNAME_DUPLICATE [{} {}] traceId={}: {}",
        request.getMethod(),
        request.getRequestURI(),
        traceId,
        ex.getMessage());

    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(
            buildApiError(
                HttpStatus.BAD_REQUEST,
                "USERNAME_DUPLICATE",
                ex.getMessage(),
                request.getRequestURI(),
                traceId));
  }

  @ExceptionHandler(BadCredentialsException.class)
  public ResponseEntity<ApiError> handleBadCredentials(
      BadCredentialsException ex, HttpServletRequest request) {

    String traceId = generateTraceId();

    log.warn(
        "AUTH_ERROR [{} {}] traceId={}: {}",
        request.getMethod(),
        request.getRequestURI(),
        traceId,
        ex.getMessage());

    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body(
            buildApiError(
                HttpStatus.UNAUTHORIZED,
                "AUTH_ERROR",
                "Invalid username or password",
                request.getRequestURI(),
                traceId));
  }

  @ExceptionHandler(ConfigurationException.class)
  public ResponseEntity<ApiError> handleConfigurationException(
      ConfigurationException ex, HttpServletRequest request) {

    String traceId = generateTraceId();

    log.error(
        "CONFIG_ERROR [{} {}] traceId={}: {}",
        request.getMethod(),
        request.getRequestURI(),
        traceId,
        ex.getMessage(),
        ex);

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(
            buildApiError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "CONFIG_ERROR",
                ex.getMessage(),
                request.getRequestURI(),
                traceId));
  }

  // Helper: Build uniform API error response
  private ApiError buildApiError(
      HttpStatus status, String code, String message, String path, String traceId) {
    return new ApiError(Instant.now(), status.value(), code, message, path, traceId);
  }

  // Helper: Generate traceId for each request
  private String generateTraceId() {
    return UUID.randomUUID().toString();
  }
}
