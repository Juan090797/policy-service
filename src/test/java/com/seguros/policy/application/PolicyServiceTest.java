package com.seguros.policy.application;

import com.seguros.policy.domain.exception.PolicyAlreadyExistsException;
import com.seguros.policy.domain.exception.PolicyNotFoundException;
import com.seguros.policy.domain.model.CoverageType;
import com.seguros.policy.domain.model.Policy;
import com.seguros.policy.domain.model.PolicyStatus;
import com.seguros.policy.domain.port.PolicyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PolicyServiceTest {

    @Mock
    private PolicyRepository repository;

    @InjectMocks
    private PolicyService service;

    private Policy activePolicy;

    @BeforeEach
    void setUp() {
        activePolicy = new Policy(1L, "POL-2026-0001", "Juan Marquina Ventura", "70037932",
                CoverageType.AUTO, new BigDecimal("1250.00"),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), PolicyStatus.ACTIVE);
    }

    @Test
    void findAllWithoutStatusReturnsAllPolicies() {
        when(repository.findAll()).thenReturn(Flux.just(activePolicy));

        StepVerifier.create(service.findAll(Optional.empty()))
                .expectNext(activePolicy)
                .verifyComplete();

        verify(repository, never()).findByStatus(any());
    }

    @Test
    void findAllWithStatusDelegatesToFilteredQuery() {
        when(repository.findByStatus(PolicyStatus.ACTIVE)).thenReturn(Flux.just(activePolicy));

        StepVerifier.create(service.findAll(Optional.of(PolicyStatus.ACTIVE)))
                .expectNext(activePolicy)
                .verifyComplete();

        verify(repository, never()).findAll();
    }

    @Test
    void findByIdReturnsPolicyWhenExists() {
        when(repository.findById(1L)).thenReturn(Mono.just(activePolicy));

        StepVerifier.create(service.findById(1L))
                .expectNext(activePolicy)
                .verifyComplete();
    }

    @Test
    void findByIdSignalsNotFoundWhenEmpty() {
        when(repository.findById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(service.findById(99L))
                .expectError(PolicyNotFoundException.class)
                .verify();
    }

    @Test
    void createSavesWhenPolicyNumberIsUnique() {
        when(repository.existsByPolicyNumber("POL-2026-0001")).thenReturn(Mono.just(false));
        when(repository.save(activePolicy)).thenReturn(Mono.just(activePolicy));

        StepVerifier.create(service.create(activePolicy))
                .expectNext(activePolicy)
                .verifyComplete();
    }

    @Test
    void createSignalsConflictWhenPolicyNumberExists() {
        when(repository.existsByPolicyNumber("POL-2026-0001")).thenReturn(Mono.just(true));

        StepVerifier.create(service.create(activePolicy))
                .expectError(PolicyAlreadyExistsException.class)
                .verify();

        verify(repository, never()).save(any());
    }

    @Test
    void updateMergesChangesPreservingIdAndStatus() {
        var changes = Policy.create("POL-2026-0001", "Nombre Actualizado", "70037932",
                CoverageType.HOME, new BigDecimal("1999.99"),
                LocalDate.of(2026, 2, 1), LocalDate.of(2027, 1, 31));
        when(repository.findById(1L)).thenReturn(Mono.just(activePolicy));
        when(repository.save(any(Policy.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0, Policy.class)));

        StepVerifier.create(service.update(1L, changes))
                .expectNextMatches(updated -> updated.id().equals(1L)
                        && updated.insuredName().equals("Nombre Actualizado")
                        && updated.coverageType() == CoverageType.HOME
                        && updated.premium().compareTo(new BigDecimal("1999.99")) == 0
                        && updated.status() == PolicyStatus.ACTIVE)
                .verifyComplete();
    }

    @Test
    void updateSignalsNotFoundWhenPolicyDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(service.update(99L, activePolicy))
                .expectError(PolicyNotFoundException.class)
                .verify();

        verify(repository, never()).save(any());
    }

    @Test
    void cancelTransitionsPolicyToCancelled() {
        when(repository.findById(1L)).thenReturn(Mono.just(activePolicy));
        when(repository.save(any(Policy.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0, Policy.class)));

        StepVerifier.create(service.cancel(1L))
                .expectNextMatches(cancelled -> cancelled.status() == PolicyStatus.CANCELLED
                        && cancelled.id().equals(1L))
                .verifyComplete();
    }

    @Test
    void cancelSignalsNotFoundWhenPolicyDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(service.cancel(99L))
                .expectError(PolicyNotFoundException.class)
                .verify();
    }

    @Test
    void deleteRemovesExistingPolicy() {
        when(repository.findById(1L)).thenReturn(Mono.just(activePolicy));
        when(repository.deleteById(1L)).thenReturn(Mono.empty());

        StepVerifier.create(service.deleteById(1L))
                .verifyComplete();

        verify(repository).deleteById(1L);
    }

    @Test
    void deleteSignalsNotFoundWhenPolicyDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(service.deleteById(99L))
                .expectError(PolicyNotFoundException.class)
                .verify();

        verify(repository, never()).deleteById(anyLong());
    }
}
