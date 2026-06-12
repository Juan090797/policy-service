package com.seguros.policy.infrastructure.persistence;

import com.seguros.policy.domain.model.CoverageType;
import com.seguros.policy.domain.model.Policy;
import com.seguros.policy.domain.model.PolicyStatus;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Table("policies")
public record PolicyEntity(
        @Id Long id,
        String policyNumber,
        String insuredName,
        String insuredDocument,
        String coverageType,
        BigDecimal premium,
        LocalDate startDate,
        LocalDate endDate,
        String status
) {

    public static PolicyEntity fromDomain(Policy policy) {
        return new PolicyEntity(
                policy.id(),
                policy.policyNumber(),
                policy.insuredName(),
                policy.insuredDocument(),
                policy.coverageType().name(),
                policy.premium(),
                policy.startDate(),
                policy.endDate(),
                policy.status().name()
        );
    }

    public Policy toDomain() {
        return new Policy(
                id,
                policyNumber,
                insuredName,
                insuredDocument,
                CoverageType.valueOf(coverageType),
                premium,
                startDate,
                endDate,
                PolicyStatus.valueOf(status)
        );
    }
}
