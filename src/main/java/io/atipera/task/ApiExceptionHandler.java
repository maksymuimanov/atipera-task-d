package io.atipera.task;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiError> handleApiException(ApiException cause) {
        return ResponseEntity.status(cause.getStatus())
                .body(ApiError.from(cause));
    }

    @ExceptionHandler
    public ResponseEntity<ApiError> handleNotFoundException(HttpClientErrorException.NotFound cause) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiError.notFound(cause));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleException(Exception cause) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiError.internalServer(cause));
    }
}
