package com.seguros.policy.infrastructure.web;

import com.seguros.policy.domain.exception.PolicyAlreadyExistsException;
import com.seguros.policy.domain.exception.PolicyNotFoundException;
import com.seguros.policy.domain.model.CoverageType;
import com.seguros.policy.domain.model.Policy;
import com.seguros.policy.domain.model.PolicyStatus;
import com.seguros.policy.domain.port.PolicyUseCases;
import com.seguros.policy.infrastructure.web.dto.PolicyRequest;
import com.seguros.policy.infrastructure.web.dto.PolicyResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@WebFluxTest(PolicyController.class)
class PolicyControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private PolicyUseCases policyUseCases;

    private Policy activePolicy;
    private PolicyRequest validRequest;

    @BeforeEach
    void setUp() {
        activePolicy = new Policy(1L, "POL-2026-0001", "Juan Marquina Ventura", "70037932",
                CoverageType.AUTO, new BigDecimal("1250.00"),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), PolicyStatus.ACTIVE);
        validRequest = new PolicyRequest("POL-2026-0100", "Lucía Fernández", "71234567",
                CoverageType.HOME, new BigDecimal("980.00"),
                LocalDate.of(2026, 7, 1), LocalDate.of(2027, 6, 30));
    }

    @Test
    void getAllPoliciesReturns200WithEnvelope() {
        when(policyUseCases.findAll(Optional.empty())).thenReturn(Flux.just(activePolicy));

        webTestClient.get().uri("/api/v1/policies")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.message").isEqualTo("Pólizas obtenidas correctamente")
                .jsonPath("$.data.length()").isEqualTo(1)
                .jsonPath("$.data[0].policyNumber").isEqualTo("POL-2026-0001")
                .jsonPath("$.timestamp").exists();
    }

    @Test
    void getPoliciesFilteredByStatusReturns200() {
        when(policyUseCases.findAll(Optional.of(PolicyStatus.ACTIVE)))
                .thenReturn(Flux.just(activePolicy));

        webTestClient.get().uri("/api/v1/policies?status=ACTIVE")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.data[0].status").isEqualTo("ACTIVE");
    }

    @Test
    void getPoliciesWithInvalidStatusReturns400() {
        webTestClient.get().uri("/api/v1/policies?status=INVALIDO")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.data.status").isEqualTo(400);
    }

    @Test
    void streamPoliciesEmitsEventStream() {
        when(policyUseCases.findAll(Optional.empty())).thenReturn(Flux.just(activePolicy));

        var responseBody = webTestClient.get().uri("/api/v1/policies/stream")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().isOk()
                .returnResult(PolicyResponse.class)
                .getResponseBody();

        StepVerifier.create(responseBody)
                .expectNextMatches(policy -> policy.policyNumber().equals("POL-2026-0001"))
                .verifyComplete();
    }

    @Test
    void getPolicyByIdReturns200() {
        when(policyUseCases.findById(1L)).thenReturn(Mono.just(activePolicy));

        webTestClient.get().uri("/api/v1/policies/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.data.id").isEqualTo(1)
                .jsonPath("$.data.insuredName").isEqualTo("Juan Marquina Ventura");
    }

    @Test
    void getPolicyByIdReturns404WhenNotFound() {
        when(policyUseCases.findById(99L))
                .thenReturn(Mono.error(new PolicyNotFoundException(99L)));

        webTestClient.get().uri("/api/v1/policies/99")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.message").isEqualTo("Póliza no encontrada con id: 99")
                .jsonPath("$.data.status").isEqualTo(404)
                .jsonPath("$.data.path").isEqualTo("/api/v1/policies/99");
    }

    @Test
    void createPolicyReturns201() {
        when(policyUseCases.create(any(Policy.class))).thenReturn(Mono.just(activePolicy));

        webTestClient.post().uri("/api/v1/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(validRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.message").isEqualTo("Póliza creada correctamente")
                .jsonPath("$.data.id").isEqualTo(1);
    }

    @Test
    void createPolicyReturns409WhenDuplicated() {
        when(policyUseCases.create(any(Policy.class)))
                .thenReturn(Mono.error(new PolicyAlreadyExistsException("POL-2026-0100")));

        webTestClient.post().uri("/api/v1/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(validRequest)
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.message").isEqualTo("Ya existe una póliza con número: POL-2026-0100")
                .jsonPath("$.data.status").isEqualTo(409);
    }

    @Test
    void createPolicyReturns400OnInvalidFields() {
        var invalidRequest = new PolicyRequest("", "Sin Numero", "12345678",
                CoverageType.AUTO, new BigDecimal("-50"),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));

        webTestClient.post().uri("/api/v1/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.data.status").isEqualTo(400);
    }

    @Test
    void updatePolicyReturns200() {
        when(policyUseCases.update(eq(1L), any(Policy.class)))
                .thenReturn(Mono.just(activePolicy));

        webTestClient.put().uri("/api/v1/policies/1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(validRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.message").isEqualTo("Póliza actualizada correctamente")
                .jsonPath("$.data.id").isEqualTo(1);
    }

    @Test
    void cancelPolicyReturns200WithCancelledStatus() {
        when(policyUseCases.cancel(1L)).thenReturn(Mono.just(activePolicy.cancelled()));

        webTestClient.patch().uri("/api/v1/policies/1/cancel")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.data.status").isEqualTo("CANCELLED")
                .jsonPath("$.data.inForce").isEqualTo(false);
    }

    @Test
    void deletePolicyReturns200WithMessage() {
        when(policyUseCases.deleteById(1L)).thenReturn(Mono.empty());

        webTestClient.delete().uri("/api/v1/policies/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.message").isEqualTo("Póliza eliminada correctamente")
                .jsonPath("$.data").doesNotExist();
    }

    @Test
    void deletePolicyReturns404WhenNotFound() {
        when(policyUseCases.deleteById(99L))
                .thenReturn(Mono.error(new PolicyNotFoundException(99L)));

        webTestClient.delete().uri("/api/v1/policies/99")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false);
    }
}
