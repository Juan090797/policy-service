package com.seguros.policy.infrastructure.persistence;

import com.seguros.policy.domain.model.Policy;
import com.seguros.policy.domain.model.PolicyStatus;
import com.seguros.policy.domain.port.PolicyRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public class PolicyRepositoryAdapter implements PolicyRepository {

    private final PolicyR2dbcRepository r2dbcRepository;

    public PolicyRepositoryAdapter(PolicyR2dbcRepository r2dbcRepository) {
        this.r2dbcRepository = r2dbcRepository;
    }

    @Override
    public Flux<Policy> findAll() {
        return r2dbcRepository.findAll()
                .map(PolicyEntity::toDomain);
    }

    @Override
    public Flux<Policy> findByStatus(PolicyStatus status) {
        return r2dbcRepository.findByStatus(status.name())
                .map(PolicyEntity::toDomain);
    }

    @Override
    public Mono<Policy> findById(Long id) {
        return r2dbcRepository.findById(id)
                .map(PolicyEntity::toDomain);
    }

    @Override
    public Mono<Policy> findByPolicyNumber(String policyNumber) {
        return r2dbcRepository.findByPolicyNumber(policyNumber)
                .map(PolicyEntity::toDomain);
    }

    @Override
    public Mono<Boolean> existsByPolicyNumber(String policyNumber) {
        return r2dbcRepository.existsByPolicyNumber(policyNumber);
    }

    @Override
    public Mono<Policy> save(Policy policy) {
        return Mono.just(policy)
                .map(PolicyEntity::fromDomain)
                .flatMap(r2dbcRepository::save)
                .map(PolicyEntity::toDomain);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return r2dbcRepository.deleteById(id);
    }
}
