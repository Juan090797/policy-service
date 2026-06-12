package com.seguros.policy.infrastructure.web.dto;

import com.seguros.policy.domain.model.CoverageType;
import com.seguros.policy.domain.model.Policy;
import com.seguros.policy.domain.model.PolicyStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PolicyResponse(
        Long id,
        String policyNumber,
        String insuredName,
        String insuredDocument,
        CoverageType coverageType,
        BigDecimal premium,
        LocalDate startDate,
        LocalDate endDate,
        PolicyStatus status,
        boolean inForce
) {

    public static PolicyResponse from(Policy policy) {
        return new PolicyResponse(
                policy.id(),
                policy.policyNumber(),
                policy.insuredName(),
                policy.insuredDocument(),
                policy.coverageType(),
                policy.premium(),
                policy.startDate(),
                policy.endDate(),
                policy.status(),
                policy.isInForce(LocalDate.now())
        );
    }
}
