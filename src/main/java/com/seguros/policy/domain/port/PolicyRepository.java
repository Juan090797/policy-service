package com.seguros.policy.domain.port;

import com.seguros.policy.domain.model.Policy;
import com.seguros.policy.domain.model.PolicyStatus;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PolicyRepository {

    Flux<Policy> findAll();

    Flux<Policy> findByStatus(PolicyStatus status);

    Mono<Policy> findById(Long id);

    Mono<Policy> findByPolicyNumber(String policyNumber);

    Mono<Boolean> existsByPolicyNumber(String policyNumber);

    Mono<Policy> save(Policy policy);

    Mono<Void> deleteById(Long id);
}
