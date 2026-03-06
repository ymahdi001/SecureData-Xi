package fr.pd2s.backend.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    UNEXPECTED_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected server error"),
    REMOTE_SERVICE_ERROR(HttpStatus.BAD_GATEWAY, "Error while calling external service"),
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "Validation error"),
    MALFORMED_JSON(HttpStatus.BAD_REQUEST, "Malformed JSON request"),
    AUTH_ERROR(HttpStatus.UNAUTHORIZED, "Invalid username or password"),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "Token is invalid"),
    EXPIRED_TOKEN(HttpStatus.UNAUTHORIZED, "Token has expired"),
    USERNAME_DUPLICATE(HttpStatus.BAD_REQUEST, "Username already exists");

    private final HttpStatus status;
    private final String defaultMessage;

    ErrorCode(HttpStatus status, String defaultMessage) {
        this.status = status;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}