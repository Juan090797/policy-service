package com.seguros.policy.infrastructure.persistence;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PolicyR2dbcRepository extends ReactiveCrudRepository<PolicyEntity, Long> {

    Flux<PolicyEntity> findByStatus(String status);

    Mono<PolicyEntity> findByPolicyNumber(String policyNumber);

    Mono<Boolean> existsByPolicyNumber(String policyNumber);
}
