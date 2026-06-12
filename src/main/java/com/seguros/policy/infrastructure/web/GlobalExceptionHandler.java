package com.seguros.policy.infrastructure.web;

import com.seguros.policy.domain.exception.PolicyAlreadyExistsException;
import com.seguros.policy.domain.exception.PolicyNotFoundException;
import com.seguros.policy.infrastructure.web.dto.ApiResponse;
import com.seguros.policy.infrastructure.web.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PolicyNotFoundException.class)
    public Mono<ResponseEntity<ApiResponse<ErrorResponse>>> handleNotFound(PolicyNotFoundException ex,
                                                                           ServerWebExchange exchange) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), exchange);
    }

    @ExceptionHandler(PolicyAlreadyExistsException.class)
    public Mono<ResponseEntity<ApiResponse<ErrorResponse>>> handleConflict(PolicyAlreadyExistsException ex,
                                                                           ServerWebExchange exchange) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage(), exchange);
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<ApiResponse<ErrorResponse>>> handleValidation(WebExchangeBindException ex,
                                                                             ServerWebExchange exchange) {
        var message = ex.getFieldErrors().stream()
                .map(error -> "%s: %s".formatted(error.getField(), error.getDefaultMessage()))
                .sorted()
                .collect(Collectors.joining("; "));
        return buildResponse(HttpStatus.BAD_REQUEST, message, exchange);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Mono<ResponseEntity<ApiResponse<ErrorResponse>>> handleIllegalArgument(IllegalArgumentException ex,
                                                                                  ServerWebExchange exchange) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), exchange);
    }

    @ExceptionHandler(ServerWebInputException.class)
    public Mono<ResponseEntity<ApiResponse<ErrorResponse>>> handleBadInput(ServerWebInputException ex,
                                                                           ServerWebExchange exchange) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getReason(), exchange);
    }

    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<ApiResponse<ErrorResponse>>> handleGeneric(Exception ex,
                                                                          ServerWebExchange exchange) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno inesperado", exchange);
    }

    private Mono<ResponseEntity<ApiResponse<ErrorResponse>>> buildResponse(HttpStatus status, String message,
                                                                           ServerWebExchange exchange) {
        return Mono.fromSupplier(() -> ResponseEntity
                .status(status)
                .body(ApiResponse.fail(message,
                        ErrorResponse.of(status, exchange.getRequest().getPath().value()))));
    }
}
