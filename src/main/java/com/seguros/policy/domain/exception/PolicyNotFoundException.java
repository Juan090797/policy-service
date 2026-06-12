package com.seguros.policy.domain.exception;

public class PolicyNotFoundException extends RuntimeException {

    public PolicyNotFoundException(Long id) {
        super("Póliza no encontrada con id: " + id);
    }
}
