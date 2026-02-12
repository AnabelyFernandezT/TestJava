package com.test.trestproject.application.service.impl;

import com.test.trestproject.application.dto.CreateMovementRequest;
import com.test.trestproject.application.dto.GenericResponse;
import com.test.trestproject.application.service.MovementService;
import com.test.trestproject.domain.repository.MovementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MovementServiceImpl implements MovementService {

    private final MovementRepository movementRepository;
    private final TransactionTemplate transactionTemplate;

    @Override
    public Mono<GenericResponse> createMovement(CreateMovementRequest request) {
        log.info("Creating new movement for account: {} using Stored Procedure", request.getAccountId());

        return Mono.fromCallable(() ->
            transactionTemplate.execute(status ->
                movementRepository.insertMovementSP(
                    request.getAccountId(),
                    request.getMovementType(),
                    request.getAmount()
                )
            )
        )
        .subscribeOn(Schedulers.boundedElastic())
        .doOnSuccess(response -> log.info("Movement creation result: {} - {}", response.getSuccess(), response.getMessage()))
        .doOnError(error -> log.error("Error creating movement: {}", error.getMessage()));
    }
}
