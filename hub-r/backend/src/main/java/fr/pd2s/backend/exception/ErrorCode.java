package fr.pd2s.backend.exception;

import org.springframework.http.HttpStatus;

/**
 * Enum representing application-specific error codes. Each code has an associated HTTP status and a
 * default error message.
 */
public enum ErrorCode {
  /** Unexpected server error (500). */
  UNEXPECTED_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected server error"),

  /** Error while calling an external service (502). */
  REMOTE_SERVICE_ERROR(HttpStatus.BAD_GATEWAY, "Error while calling external service"),

  /** Validation error (400). */
  VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "Validation error"),

  /** Malformed JSON request (400). */
  MALFORMED_JSON(HttpStatus.BAD_REQUEST, "Malformed JSON request"),

  /** Authentication error: invalid username or password (401). */
  AUTH_ERROR(HttpStatus.UNAUTHORIZED, "Invalid username or password"),

  /** Token is invalid (401). */
  INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "Token is invalid"),

  /** Token has expired (401). */
  EXPIRED_TOKEN(HttpStatus.UNAUTHORIZED, "Token has expired"),

  /** Username already exists (400). */
  USERNAME_DUPLICATE(HttpStatus.BAD_REQUEST, "Username already exists");

  private final HttpStatus status;
  private final String defaultMessage;

  ErrorCode(HttpStatus status, String defaultMessage) {
    this.status = status;
    this.defaultMessage = defaultMessage;
  }

  /** Returns the associated HTTP status. */
  public HttpStatus getStatus() {
    return status;
  }

  /** Returns the default error message. */
  public String getDefaultMessage() {
    return defaultMessage;
  }
}
