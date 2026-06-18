package io.atipera.task;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.http.HttpStatus;

@Data
@EqualsAndHashCode(callSuper = true)
public class ApiException extends RuntimeException {
    private final HttpStatus status;

    public static ApiException notFound(String message, Throwable cause) {
        return new ApiException(HttpStatus.NOT_FOUND, message, cause);
    }

    public static ApiException internalServer(String message, Throwable cause) {
        return new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, message, cause);
    }

    public ApiException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }
}
