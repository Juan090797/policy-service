package com.seguros.policy.infrastructure.web.dto;

import org.springframework.http.HttpStatus;

public record ErrorResponse(
        int status,
        String error,
        String path
) {

    public static ErrorResponse of(HttpStatus status, String path) {
        return new ErrorResponse(status.value(), status.getReasonPhrase(), path);
    }
}
