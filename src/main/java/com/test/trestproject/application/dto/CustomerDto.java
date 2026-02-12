package com.test.trestproject.application.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerDto {
    private Long customerId;
    private String name;
    private String address;
    private String phone;
    private Boolean status;
}