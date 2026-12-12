package com.fooddelivery.common.exception;

import java.time.Instant;

/** Consistent JSON error body produced by GlobalExceptionHandler. */
public record ErrorResponse(
        int status,
        String error,
        String message,
        String path,
        Instant timestamp
) {
}
