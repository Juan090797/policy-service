package com.seguros.policy.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public record Policy(
        Long id,
        String policyNumber,
        String insuredName,
        String insuredDocument,
        CoverageType coverageType,
        BigDecimal premium,
        LocalDate startDate,
        LocalDate endDate,
        PolicyStatus status
) {

    public Policy {
        Objects.requireNonNull(policyNumber, "policyNumber es obligatorio");
        Objects.requireNonNull(insuredName, "insuredName es obligatorio");
        Objects.requireNonNull(coverageType, "coverageType es obligatorio");
        Objects.requireNonNull(premium, "premium es obligatorio");
        Objects.requireNonNull(startDate, "startDate es obligatorio");
        Objects.requireNonNull(endDate, "endDate es obligatorio");

        if (premium.signum() <= 0) {
            throw new IllegalArgumentException("La prima debe ser mayor a cero");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("endDate no puede ser anterior a startDate");
        }
        status = Objects.requireNonNullElse(status, PolicyStatus.ACTIVE);
    }

    public static Policy create(String policyNumber, String insuredName, String insuredDocument,
                                CoverageType coverageType, BigDecimal premium,
                                LocalDate startDate, LocalDate endDate) {
        return new Policy(null, policyNumber, insuredName, insuredDocument,
                coverageType, premium, startDate, endDate, PolicyStatus.ACTIVE);
    }

    public Policy withId(Long newId) {
        return new Policy(newId, policyNumber, insuredName, insuredDocument,
                coverageType, premium, startDate, endDate, status);
    }

    public Policy cancelled() {
        return new Policy(id, policyNumber, insuredName, insuredDocument,
                coverageType, premium, startDate, endDate, PolicyStatus.CANCELLED);
    }

    public boolean isInForce(LocalDate today) {
        return status == PolicyStatus.ACTIVE && !endDate.isBefore(today);
    }
}
