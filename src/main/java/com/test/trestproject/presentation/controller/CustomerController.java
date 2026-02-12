package com.test.trestproject.presentation.controller;

import com.test.trestproject.application.dto.CreateCustomerRequest;
import com.test.trestproject.application.dto.CustomerDto;
import com.test.trestproject.application.dto.GenericResponse;
import com.test.trestproject.application.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Tag(name = "Customer", description = "Customer management APIs")
public class CustomerController {
    
    private final CustomerService customerService;
    
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(
        summary = "Get all customers",
        description = "Retrieves all customers from database using Stored Procedure"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved customers"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public Flux<CustomerDto> getAllCustomers() {
        return customerService.getAllCustomers();
    }
    
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(
        summary = "Get customer by ID",
        description = "Retrieves a specific customer by ID using Stored Procedure"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved customer"),
        @ApiResponse(responseCode = "404", description = "Customer not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public Mono<CustomerDto> getCustomerById(
        @Parameter(description = "Customer ID", required = true)
        @PathVariable Long id
    ) {
        return customerService.getCustomerById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
        summary = "Create new customer",
        description = "Creates a new customer using Stored Procedure"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Successfully created customer"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public Mono<GenericResponse> createCustomer(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Customer data to create",
            required = true
        )
        @RequestBody CreateCustomerRequest request
    ) {
        return customerService.createCustomer(request);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(
        summary = "Update customer",
        description = "Updates an existing customer using Stored Procedure"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully updated customer"),
        @ApiResponse(responseCode = "404", description = "Customer not found"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public Mono<GenericResponse> updateCustomer(
        @Parameter(description = "Customer ID", required = true)
        @PathVariable Long id,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Customer data to update",
            required = true
        )
        @RequestBody CreateCustomerRequest request
    ) {
        return customerService.updateCustomer(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(
        summary = "Delete customer",
        description = "Deletes a customer by ID using Stored Procedure"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully deleted customer"),
        @ApiResponse(responseCode = "404", description = "Customer not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public Mono<GenericResponse> deleteCustomer(
        @Parameter(description = "Customer ID", required = true)
        @PathVariable Long id
    ) {
        return customerService.deleteCustomer(id);
    }
}
