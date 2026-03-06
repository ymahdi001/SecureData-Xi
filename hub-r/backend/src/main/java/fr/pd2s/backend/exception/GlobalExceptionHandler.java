package fr.pd2s.backend.exception;

import fr.pd2s.backend.model.ApiError;
import fr.pd2s.backend.model.ErrorResponse;
import java.time.Instant;
import java.util.UUID;
import java.util.stream.Collectors;

import fr.univ.pd2s.common_auth.exception.InvalidTokenException;
import fr.univ.pd2s.common_auth.exception.TokenExpiredException;
import fr.univ.pd2s.common_auth.exception.UsernameAlreadyExistsException;
import jakarta.servlet.http.HttpServletRequest;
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
import org.springframework.web.client.RestClientException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
  private static final String MALFORMED_JSON_MESSAGE = "Malformed JSON request";

  @Autowired
  private MessageSource messageSource;
  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<ApiError> handleStatusException(
          ResponseStatusException ex,
          HttpServletRequest request) {

    String traceId = generateTraceId();

    HttpStatus status = (HttpStatus) ex.getStatusCode();
    String message = ex.getReason() != null ? ex.getReason() : status.getReasonPhrase();

    log.warn(
            "STATUS_EXCEPTION [{} {}] traceId={} status={}: {}",
            request.getMethod(),
            request.getRequestURI(),
            traceId,
            status.value(),
            message
    );

    return buildResponse(
            ErrorCode.UNEXPECTED_ERROR,
            message,
            request,
            traceId
    );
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

    return buildResponse(
            ErrorCode.UNEXPECTED_ERROR,
            ErrorCode.UNEXPECTED_ERROR.getDefaultMessage(),
            request,
            traceId
    );

  }

  @ExceptionHandler(RestClientException.class)
  public ResponseEntity<ApiError> handleRestClientException(
          RestClientException ex,
          HttpServletRequest request) {

    String traceId = generateTraceId();

    log.error(
            "REMOTE_SERVICE_ERROR [{} {}] traceId={}: {}",
            request.getMethod(),
            request.getRequestURI(),
            traceId,
            ex.getMessage(),
            ex
    );

    return buildResponse(
            ErrorCode.REMOTE_SERVICE_ERROR,
            ErrorCode.REMOTE_SERVICE_ERROR.getDefaultMessage(),
            request,
            traceId
    );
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

    String message = errors.isBlank() ? ErrorCode.VALIDATION_ERROR.getDefaultMessage() : errors;

    return buildResponse(
            ErrorCode.VALIDATION_ERROR,
            message,
            request,
            traceId
    );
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

    return buildResponse(
            ErrorCode.VALIDATION_ERROR,
            message,
            request,
            traceId
    );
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

    return buildResponse(
            ErrorCode.MALFORMED_JSON,
            ErrorCode.MALFORMED_JSON.getDefaultMessage(),
            request,
            traceId
    );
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

    return buildResponse(
            ErrorCode.AUTH_ERROR,       // utilise ton enum
            ErrorCode.AUTH_ERROR.getDefaultMessage(), // message par défaut de l’enum
            request,
            traceId
    );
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

    return buildResponse(
            ErrorCode.INVALID_TOKEN,
            ErrorCode.INVALID_TOKEN.getDefaultMessage(),
            request,
            traceId
    );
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

    return buildResponse(
            ErrorCode.EXPIRED_TOKEN,
            ErrorCode.EXPIRED_TOKEN.getDefaultMessage(),
            request,
            traceId
    );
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

    return buildResponse(
            ErrorCode.USERNAME_DUPLICATE,
            ex.getMessage(),
            request,
            traceId
    );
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

    return buildResponse(
            ErrorCode.AUTH_ERROR,
            ErrorCode.AUTH_ERROR.getDefaultMessage(),
            request,
            traceId
    );
  }


  // Helper: Generate traceId for each request
  private String generateTraceId() {
    return UUID.randomUUID().toString();
  }

  private ResponseEntity<ApiError> buildResponse(
          ErrorCode code, String message, HttpServletRequest request, String traceId) {

    return ResponseEntity.status(code.getStatus())
            .body(
                    new ApiError(
                            Instant.now(),
                            code.getStatus().value(),
                            code.name(),
                            message,
                            request.getRequestURI(),
                            traceId));
  }
}
