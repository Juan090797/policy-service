package com.seguros.policy.domain.port;

import com.seguros.policy.domain.model.Policy;
import com.seguros.policy.domain.model.PolicyStatus;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Optional;

public interface PolicyUseCases {

    Flux<Policy> findAll(Optional<PolicyStatus> status);

    Mono<Policy> findById(Long id);

    Mono<Policy> create(Policy policy);

    Mono<Policy> update(Long id, Policy changes);

    Mono<Policy> cancel(Long id);

    Mono<Void> deleteById(Long id);
}
