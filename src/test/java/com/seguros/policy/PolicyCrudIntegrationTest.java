package com.seguros.policy;

import com.seguros.policy.domain.model.CoverageType;
import com.seguros.policy.infrastructure.web.dto.ApiResponse;
import com.seguros.policy.infrastructure.web.dto.PolicyRequest;
import com.seguros.policy.infrastructure.web.dto.PolicyResponse;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PolicyCrudIntegrationTest {

    private static final ParameterizedTypeReference<ApiResponse<PolicyResponse>> POLICY_ENVELOPE =
            new ParameterizedTypeReference<>() {
            };

    @Autowired
    private WebTestClient webTestClient;

    private static Long createdPolicyId;

    @Test
    @Order(1)
    void listReturnsSeedPoliciesWrappedInEnvelope() {
        webTestClient.get().uri("/api/v1/policies")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.data.length()").value(size -> assertThat((Integer) size).isGreaterThanOrEqualTo(3));
    }

    @Test
    @Order(2)
    void createPolicyPersistsAndReturns201() {
        var request = new PolicyRequest("POL-IT-0001", "Integración Test", "99887766",
                CoverageType.HEALTH, new BigDecimal("750.00"),
                LocalDate.of(2026, 8, 1), LocalDate.of(2027, 7, 31));

        var response = webTestClient.post().uri("/api/v1/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(POLICY_ENVELOPE)
                .returnResult()
                .getResponseBody();

        var envelope = Objects.requireNonNull(response);
        assertThat(envelope.success()).isTrue();
        assertThat(envelope.data().policyNumber()).isEqualTo("POL-IT-0001");
        createdPolicyId = envelope.data().id();
    }

    @Test
    @Order(3)
    void createDuplicateReturns409() {
        var request = new PolicyRequest("POL-IT-0001", "Duplicado", "11112222",
                CoverageType.AUTO, new BigDecimal("100.00"),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));

        webTestClient.post().uri("/api/v1/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.data.status").isEqualTo(409);
    }

    @Test
    @Order(4)
    void updatePolicyModifiesData() {
        var request = new PolicyRequest("POL-IT-0001", "Integración Actualizada", "99887766",
                CoverageType.LIFE, new BigDecimal("999.00"),
                LocalDate.of(2026, 8, 1), LocalDate.of(2027, 7, 31));

        webTestClient.put().uri("/api/v1/policies/{id}", createdPolicyId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data.insuredName").isEqualTo("Integración Actualizada")
                .jsonPath("$.data.coverageType").isEqualTo("LIFE");
    }

    @Test
    @Order(5)
    void cancelPolicyChangesStatus() {
        webTestClient.patch().uri("/api/v1/policies/{id}/cancel", createdPolicyId)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data.status").isEqualTo("CANCELLED");
    }

    @Test
    @Order(6)
    void deletePolicyThenGetReturns404() {
        webTestClient.delete().uri("/api/v1/policies/{id}", createdPolicyId)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true);

        webTestClient.get().uri("/api/v1/policies/{id}", createdPolicyId)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false);
    }
}
