package com.test.trestproject.application.service;

import com.test.trestproject.application.dto.CreateCustomerRequest;
import com.test.trestproject.application.dto.CreateUserRequest;
import com.test.trestproject.application.dto.GenericResponse;
import com.test.trestproject.application.dto.UpdateUserRequest;
import com.test.trestproject.application.dto.CustomerDto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CustomerService {
    Flux<CustomerDto> getAllCustomers();
    
    Mono<CustomerDto> getCustomerById(Long customerId);
    
    Mono<GenericResponse> createCustomer(CreateCustomerRequest request);
    
    Mono<GenericResponse> updateCustomer(Long customerId, CreateCustomerRequest request);
    
    Mono<GenericResponse> deleteCustomer(Long customerId);

}
