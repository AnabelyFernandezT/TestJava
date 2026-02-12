package com.test.trestproject.application.service.impl;

import com.test.trestproject.application.dto.CreateCustomerRequest;
import com.test.trestproject.application.dto.CustomerDto;
import com.test.trestproject.application.dto.GenericResponse;
import com.test.trestproject.application.mapper.CustomerMapper;
import com.test.trestproject.application.service.CustomerService;
import com.test.trestproject.domain.entity.Customer;
import com.test.trestproject.domain.repository.CustomerRepository;
import com.test.trestproject.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CustomerServiceImpl implements CustomerService {
    
    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;
    private final TransactionTemplate transactionTemplate;
    
    @Override
    public Flux<CustomerDto> getAllCustomers() {
        log.info("Getting all customers using Stored Procedure");
        
        return Mono.fromCallable(() -> 
            transactionTemplate.execute(status -> {
                List<Customer> customers = customerRepository.getAllCustomersSP();
                return customerMapper.toDTOList(customers);
            })
        )
        .subscribeOn(Schedulers.boundedElastic())
        .flatMapMany(Flux::fromIterable)
        .doOnComplete(() -> log.info("Successfully retrieved all customers"))
        .doOnError(error -> log.error("Error getting customers: {}", error.getMessage()));
    }
    
    @Override
    public Mono<CustomerDto> getCustomerById(Long customerId) {
        log.info("Getting customer by id: {} using Stored Procedure", customerId);

        return Mono.fromCallable(() -> 
            transactionTemplate.execute(status -> {
                status.setRollbackOnly();  // Read-only transaction
                return customerRepository.getCustomerByIdSP(customerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));
            })
        )
        .subscribeOn(Schedulers.boundedElastic())
        .map(customerMapper::toDTO)
        .doOnSuccess(customer -> log.info("Successfully retrieved customer: {}", customer.getName()))
        .doOnError(error -> log.error("Error getting customer: {}", error.getMessage()));
    }

    @Override
    public Mono<GenericResponse> createCustomer(CreateCustomerRequest request) {
        log.info("Creating new customer using Stored Procedure");

        return Mono.fromCallable(() ->
            transactionTemplate.execute(status -> 
                customerRepository.createCustomerSP(
                    request.getName(),
                    request.getAddress(),
                    request.getPhone(),
                    request.getPassword()
                )
            )
        )
        .subscribeOn(Schedulers.boundedElastic())
        .doOnSuccess(response -> log.info("Customer creation result: {} - {}", response.getSuccess(), response.getMessage()))
        .doOnError(error -> log.error("Error creating customer: {}", error.getMessage()));
    }

    @Override
    public Mono<GenericResponse> updateCustomer(Long customerId, CreateCustomerRequest request) {
        log.info("Updating customer with id: {} using Stored Procedure", customerId);

        return Mono.fromCallable(() ->
            transactionTemplate.execute(status -> 
                customerRepository.updateCustomerSP(
                    customerId,  
                    request.getName(),
                    request.getAddress(),
                    request.getPhone(),
                    request.getPassword()
                )
            )
        )
        .subscribeOn(Schedulers.boundedElastic())
        .doOnSuccess(response -> log.info("Customer update result: {} - {}", response.getSuccess(), response.getMessage()))
        .doOnError(error -> log.error("Error updating customer: {}", error.getMessage()));
    }

    @Override
    public Mono<GenericResponse> deleteCustomer(Long customerId) {
        log.info("Deleting customer with id: {} using Stored Procedure", customerId);

        return Mono.fromCallable(() ->
            transactionTemplate.execute(status -> 
                customerRepository.deleteCustomerSP(customerId)
            )
        )
        .subscribeOn(Schedulers.boundedElastic())
        .doOnSuccess(response -> log.info("Customer deletion result: {} - {}", response.getSuccess(), response.getMessage()))
        .doOnError(error -> log.error("Error deleting customer: {}", error.getMessage()));
    }

}