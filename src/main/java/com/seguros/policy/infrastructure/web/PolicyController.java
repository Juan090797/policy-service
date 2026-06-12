package com.seguros.policy.infrastructure.web;

import com.seguros.policy.domain.model.PolicyStatus;
import com.seguros.policy.domain.port.PolicyUseCases;
import com.seguros.policy.infrastructure.web.dto.ApiResponse;
import com.seguros.policy.infrastructure.web.dto.PolicyRequest;
import com.seguros.policy.infrastructure.web.dto.PolicyResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/policies")
public class PolicyController {

    private final PolicyUseCases policyUseCases;

    public PolicyController(PolicyUseCases policyUseCases) {
        this.policyUseCases = policyUseCases;
    }

    @GetMapping
    public Mono<ApiResponse<List<PolicyResponse>>> findAll(@RequestParam Optional<PolicyStatus> status) {
        return policyUseCases.findAll(status)
                .map(PolicyResponse::from)
                .collectList()
                .map(policies -> ApiResponse.ok("Pólizas obtenidas correctamente", policies));
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<PolicyResponse> stream(@RequestParam Optional<PolicyStatus> status) {
        return policyUseCases.findAll(status)
                .map(PolicyResponse::from);
    }

    @GetMapping("/{id}")
    public Mono<ApiResponse<PolicyResponse>> findById(@PathVariable Long id) {
        return policyUseCases.findById(id)
                .map(PolicyResponse::from)
                .map(policy -> ApiResponse.ok("Póliza encontrada", policy));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ApiResponse<PolicyResponse>> create(@Valid @RequestBody PolicyRequest request) {
        return Mono.fromSupplier(request::toDomain)
                .flatMap(policyUseCases::create)
                .map(PolicyResponse::from)
                .map(policy -> ApiResponse.ok("Póliza creada correctamente", policy));
    }

    @PutMapping("/{id}")
    public Mono<ApiResponse<PolicyResponse>> update(@PathVariable Long id,
                                                    @Valid @RequestBody PolicyRequest request) {
        return Mono.fromSupplier(request::toDomain)
                .flatMap(changes -> policyUseCases.update(id, changes))
                .map(PolicyResponse::from)
                .map(policy -> ApiResponse.ok("Póliza actualizada correctamente", policy));
    }

    @PatchMapping("/{id}/cancel")
    public Mono<ApiResponse<PolicyResponse>> cancel(@PathVariable Long id) {
        return policyUseCases.cancel(id)
                .map(PolicyResponse::from)
                .map(policy -> ApiResponse.ok("Póliza cancelada correctamente", policy));
    }

    @DeleteMapping("/{id}")
    public Mono<ApiResponse<Void>> delete(@PathVariable Long id) {
        return policyUseCases.deleteById(id)
                .then(Mono.fromSupplier(() -> ApiResponse.ok("Póliza eliminada correctamente")));
    }
}
