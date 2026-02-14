package fr.univ.pd2s.backend.exception;

import fr.univ.pd2s.backend.model.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Centralized REST exception handler. Handles Crypto, Validation, JSON parsing and generic
 * exceptions.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
  @ExceptionHandler(CryptoException.class)
  public ResponseEntity<ApiError> handleCryptoException(
      CryptoException ex, HttpServletRequest request) {
    log.error(
        "CRYPTO_ERROR on [{} {}]: {}",
        request.getMethod(),
        request.getRequestURI(),
        ex.getMessage(),
        ex);

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(
            buildApiError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "CRYPTO_ERROR",
                ex.getMessage(),
                request.getRequestURI()));
  }

  //  Catch-all generic exceptions
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiError> handleGenericException(Exception ex, HttpServletRequest request) {
    log.error(
        "UNEXPECTED_ERROR on [{} {}]: {}",
        request.getMethod(),
        request.getRequestURI(),
        ex.getMessage(),
        ex);

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(
            buildApiError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "UNEXPECTED_ERROR",
                ex.getMessage(),
                request.getRequestURI()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiError> handleValidationException(
      MethodArgumentNotValidException ex, HttpServletRequest request) {
    String errors =
        ex.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getDefaultMessage)
            .collect(Collectors.joining("; "));

    log.warn(
        "VALIDATION_ERROR on [{} {}]: {}", request.getMethod(), request.getRequestURI(), errors);

    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(
            buildApiError(
                HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", errors, request.getRequestURI()));
  }

  // JSON parsing / malformed requests
  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ApiError> handleJsonParseException(
      HttpMessageNotReadableException ex, HttpServletRequest request) {
    log.warn(
        "MALFORMED_JSON on [{} {}]: {}",
        request.getMethod(),
        request.getRequestURI(),
        ex.getMessage());

    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(
            buildApiError(
                HttpStatus.BAD_REQUEST,
                "MALFORMED_JSON",
                "Malformed JSON request",
                request.getRequestURI()));
  }

  // Helper: Build uniform API error response
  private ApiError buildApiError(HttpStatus status, String code, String message, String path) {
    return new ApiError(Instant.now(), status.value(), code, message, path);
  }
}
