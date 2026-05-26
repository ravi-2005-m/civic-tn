package com.civictn.platform.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Domain-level exception. Every business error in the platform throws this with an
 * HTTP status, so the GlobalExceptionHandler can produce a uniform ApiResponse.
 */
@Getter
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public ApiException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }

    public static ApiException badRequest(String msg)   { return new ApiException(HttpStatus.BAD_REQUEST, msg); }
    public static ApiException unauthorized(String msg) { return new ApiException(HttpStatus.UNAUTHORIZED, msg); }
    public static ApiException forbidden(String msg)    { return new ApiException(HttpStatus.FORBIDDEN, msg); }
    public static ApiException notFound(String msg)     { return new ApiException(HttpStatus.NOT_FOUND, msg); }
    public static ApiException conflict(String msg)     { return new ApiException(HttpStatus.CONFLICT, msg); }
    public static ApiException tooManyRequests(String msg) { return new ApiException(HttpStatus.TOO_MANY_REQUESTS, msg); }
}
