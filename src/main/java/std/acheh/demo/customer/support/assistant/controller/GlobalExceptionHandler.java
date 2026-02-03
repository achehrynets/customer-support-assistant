package std.acheh.demo.customer.support.assistant.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import std.acheh.demo.customer.support.assistant.exception.DocumentAlreadyExistsException;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(MaxUploadSizeExceededException.class)
  public ResponseEntity<Map<String, Object>> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException ex) {
    return buildErrorResponse(
        HttpStatus.PAYLOAD_TOO_LARGE,
        "File size exceeds maximum limit",
        ex.getMessage()
    );
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
    return buildErrorResponse(
        HttpStatus.BAD_REQUEST,
        "Invalid request",
        ex.getMessage()
    );
  }

  @ExceptionHandler(DocumentAlreadyExistsException.class)
  public ResponseEntity<Map<String, Object>> handleDocumentAlreadyExistsException(IllegalArgumentException ex) {
    return buildErrorResponse(
        HttpStatus.CONFLICT,
        "Conflict",
        ex.getMessage()
    );
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
    return buildErrorResponse(
        HttpStatus.INTERNAL_SERVER_ERROR,
        "An unexpected error occurred",
        ex.getMessage()
    );
  }

  private ResponseEntity<Map<String, Object>> buildErrorResponse(HttpStatus status, String error, String message) {
    Map<String, Object> body = new HashMap<>();
    body.put("timestamp", Instant.now().toString());
    body.put("status", status.value());
    body.put("error", error);
    body.put("message", message);
    return ResponseEntity.status(status).body(body);
  }

}
