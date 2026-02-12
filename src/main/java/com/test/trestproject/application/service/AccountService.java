package com.test.trestproject.application.service;

import com.test.trestproject.application.dto.CreateAccountRequest;
import com.test.trestproject.application.dto.GenericResponse;
import reactor.core.publisher.Mono;

public interface AccountService {
    Mono<GenericResponse> createAccount(CreateAccountRequest request);
}
