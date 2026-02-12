package com.test.trestproject.application.service.impl;

import com.test.trestproject.application.dto.CreateAccountRequest;
import com.test.trestproject.application.dto.GenericResponse;
import com.test.trestproject.application.service.AccountService;
import com.test.trestproject.domain.repository.AccountRepository;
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
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final TransactionTemplate transactionTemplate;

    @Override
    public Mono<GenericResponse> createAccount(CreateAccountRequest request) {
        log.info("Creating new account with number: {} using Stored Procedure", request.getAccountNumber());

        return Mono.fromCallable(() ->
            transactionTemplate.execute(status ->
                accountRepository.insertAccountSP(
                    request.getAccountNumber(),
                    request.getAccountType(),
                    request.getInitialBalance(),
                    request.getCustomerId()
                )
            )
        )
        .subscribeOn(Schedulers.boundedElastic())
        .doOnSuccess(response -> log.info("Account creation result: {} - {}", response.getSuccess(), response.getMessage()))
        .doOnError(error -> log.error("Error creating account: {}", error.getMessage()));
    }
}
