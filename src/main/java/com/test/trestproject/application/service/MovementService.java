package com.test.trestproject.application.service;

import com.test.trestproject.application.dto.CreateMovementRequest;
import com.test.trestproject.application.dto.GenericResponse;
import reactor.core.publisher.Mono;

public interface MovementService {
    Mono<GenericResponse> createMovement(CreateMovementRequest request);
}
