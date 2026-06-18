package io.atipera.task;

import org.springframework.http.HttpStatus;

public record ApiError(
    int status,
    String message
) {
    public static ApiError from(final ApiException cause) {
        return new ApiError(cause.getStatus().value(), cause.getMessage());
    }

    public static ApiError internalServer(final Throwable cause) {
        return new ApiError(HttpStatus.INTERNAL_SERVER_ERROR.value(), cause.getMessage());
    }
}
