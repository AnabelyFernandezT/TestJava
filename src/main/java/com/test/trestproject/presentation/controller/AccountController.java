package com.test.trestproject.presentation.controller;

import com.test.trestproject.application.dto.CreateAccountRequest;
import com.test.trestproject.application.dto.GenericResponse;
import com.test.trestproject.application.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Tag(name = "Account", description = "Account management APIs")
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
        summary = "Create new account",
        description = "Creates a new account using Stored Procedure"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Successfully created account"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public Mono<GenericResponse> createAccount(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Account data to create",
            required = true
        )
        @RequestBody CreateAccountRequest request
    ) {
        return accountService.createAccount(request);
    }
}
