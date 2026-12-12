package com.fooddelivery.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Standard envelope for simple mutations that carry no payload.
 * Domain endpoints keep returning their DTOs directly.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(boolean success, String message, T data) {

    public static ApiResponse<Void> ok(String message) {
        return new ApiResponse<>(true, message, null);
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }
}
