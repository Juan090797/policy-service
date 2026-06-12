package com.seguros.policy.infrastructure.web.dto;

import com.seguros.policy.domain.model.CoverageType;
import com.seguros.policy.domain.model.Policy;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PolicyRequest(
        @NotBlank @Size(max = 20) String policyNumber,
        @NotBlank @Size(max = 120) String insuredName,
        @NotBlank @Size(max = 20) String insuredDocument,
        @NotNull CoverageType coverageType,
        @NotNull @Positive BigDecimal premium,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate
) {

    public Policy toDomain() {
        return Policy.create(policyNumber, insuredName, insuredDocument,
                coverageType, premium, startDate, endDate);
    }
}
