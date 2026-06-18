package io.atipera.task;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiError> handleApiException(final ApiException cause) {
        log.warn("API Exception occurred: {} (Status: {})", cause.getMessage(), cause.getStatus());
        return ResponseEntity.status(cause.getStatus())
                .body(ApiError.from(cause));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleException(final Exception cause) {
        log.error("Unhandled exception occurred", cause);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiError.internalServer(cause));
    }
}
