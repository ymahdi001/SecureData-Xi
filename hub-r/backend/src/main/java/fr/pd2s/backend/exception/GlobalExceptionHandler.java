package fr.pd2s.backend.exception;

import fr.pd2s.backend.model.ErrorResponse;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<ErrorResponse> handleStatusException(ResponseStatusException ex) {
    ErrorResponse errorResponse =
        new ErrorResponse(
            Instant.now(),
            ex.getStatusCode().value(),
            ((HttpStatus) ex.getStatusCode()).getReasonPhrase(),
            ex.getReason());
    return ResponseEntity.status(ex.getStatusCode()).body(errorResponse);
  }
}
