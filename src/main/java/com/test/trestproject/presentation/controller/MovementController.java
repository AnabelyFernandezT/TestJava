package com.test.trestproject.presentation.controller;

import com.test.trestproject.application.dto.CreateMovementRequest;
import com.test.trestproject.application.dto.GenericResponse;
import com.test.trestproject.application.service.MovementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/movements")
@RequiredArgsConstructor
@Tag(name = "Movement", description = "Movement management APIs")
public class MovementController {

    private final MovementService movementService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
        summary = "Create new movement",
        description = "Creates a new movement and updates account balance using Stored Procedure"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Successfully created movement"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "404", description = "Account not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public Mono<GenericResponse> createMovement(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Movement data to create",
            required = true
        )
        @RequestBody CreateMovementRequest request
    ) {
        return movementService.createMovement(request);
    }
}
