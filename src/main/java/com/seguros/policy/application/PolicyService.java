package com.seguros.policy.application;

import com.seguros.policy.domain.exception.PolicyAlreadyExistsException;
import com.seguros.policy.domain.exception.PolicyNotFoundException;
import com.seguros.policy.domain.model.Policy;
import com.seguros.policy.domain.model.PolicyStatus;
import com.seguros.policy.domain.port.PolicyRepository;
import com.seguros.policy.domain.port.PolicyUseCases;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Optional;

@Service
public class PolicyService implements PolicyUseCases {

    private final PolicyRepository repository;

    public PolicyService(PolicyRepository repository) {
        this.repository = repository;
    }

    @Override
    public Flux<Policy> findAll(Optional<PolicyStatus> status) {
        return status
                .map(repository::findByStatus)
                .orElseGet(repository::findAll);
    }

    @Override
    public Mono<Policy> findById(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(() -> new PolicyNotFoundException(id)));
    }

    @Override
    public Mono<Policy> create(Policy policy) {
        return repository.existsByPolicyNumber(policy.policyNumber())
                .filter(exists -> !exists)
                .switchIfEmpty(Mono.error(() -> new PolicyAlreadyExistsException(policy.policyNumber())))
                .flatMap(ignored -> repository.save(policy));
    }

    @Override
    public Mono<Policy> update(Long id, Policy changes) {
        return findById(id)
                .map(existing -> new Policy(
                        existing.id(),
                        changes.policyNumber(),
                        changes.insuredName(),
                        changes.insuredDocument(),
                        changes.coverageType(),
                        changes.premium(),
                        changes.startDate(),
                        changes.endDate(),
                        existing.status()))
                .flatMap(repository::save);
    }

    @Override
    public Mono<Policy> cancel(Long id) {
        return findById(id)
                .map(Policy::cancelled)
                .flatMap(repository::save);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return findById(id)
                .flatMap(policy -> repository.deleteById(policy.id()));
    }
}
