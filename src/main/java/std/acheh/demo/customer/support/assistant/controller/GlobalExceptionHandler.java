package std.acheh.demo.customer.support.assistant.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import std.acheh.demo.customer.support.assistant.dto.ErrorResponseDto;
import std.acheh.demo.customer.support.assistant.exception.DocumentAlreadyExistsException;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(MaxUploadSizeExceededException.class)
  public ResponseEntity<ErrorResponseDto> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException ex) {
    return buildErrorResponse(
        HttpStatus.PAYLOAD_TOO_LARGE,
        "File size exceeds maximum limit",
        ex.getMessage()
    );
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ErrorResponseDto> handleIllegalArgument(IllegalArgumentException ex) {
    return buildErrorResponse(
        HttpStatus.BAD_REQUEST,
        "Invalid request",
        ex.getMessage()
    );
  }

  @ExceptionHandler(DocumentAlreadyExistsException.class)
  public ResponseEntity<ErrorResponseDto> handleDocumentAlreadyExistsException(DocumentAlreadyExistsException ex) {
    return buildErrorResponse(
        HttpStatus.CONFLICT,
        "Record already exists",
        ex.getMessage()
    );
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponseDto> handleGenericException(Exception ex) {
    return buildErrorResponse(
        HttpStatus.INTERNAL_SERVER_ERROR,
        "An unexpected error occurred",
        ex.getMessage()
    );
  }

  private ResponseEntity<ErrorResponseDto> buildErrorResponse(HttpStatus status, String error, String message) {
    return ResponseEntity.status(status).body(new ErrorResponseDto(Instant.now().toString(), status.value(), error, message));
  }

}
