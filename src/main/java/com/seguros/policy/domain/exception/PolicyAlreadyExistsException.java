package com.seguros.policy.domain.exception;

public class PolicyAlreadyExistsException extends RuntimeException {

    public PolicyAlreadyExistsException(String policyNumber) {
        super("Ya existe una póliza con número: " + policyNumber);
    }
}
