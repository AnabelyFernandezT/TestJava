package com.test.trestproject.application.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateAccountRequest {
    private String accountNumber;
    private Integer accountType;
    private BigDecimal initialBalance;
    private Long customerId;
}
