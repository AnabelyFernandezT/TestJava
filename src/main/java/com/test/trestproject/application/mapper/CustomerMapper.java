package com.test.trestproject.application.mapper;

import com.test.trestproject.application.dto.CustomerDto;
import com.test.trestproject.domain.entity.Customer;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CustomerMapper {
    
    public CustomerDto toDTO(Customer customer) {
        if (customer == null) {
            return null;
        }
        
        return CustomerDto.builder()
                .customerId(customer.getCustomerId())
                .name(customer.getName())
                .address(customer.getAddress())
                .phone(customer.getPhone())
                .status(customer.getStatus())
                .build();
    }
    
    public Customer toEntity(CustomerDto dto) {
        if (dto == null) {
            return null;
        }
        
        return Customer.builder()
                .customerId(dto.getCustomerId())
                .name(dto.getName())
                .address(dto.getAddress())
                .phone(dto.getPhone())
                .status(dto.getStatus())
                .build();
    }
    
    public List<CustomerDto> toDTOList(List<Customer> customers) {
        return customers.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
}