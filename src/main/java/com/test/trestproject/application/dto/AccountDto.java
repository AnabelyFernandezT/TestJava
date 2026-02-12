package com.test.trestproject.application.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountDto {
    private Long accountId;
    private String accountNumber;
    private Integer accountType;
    private BigDecimal initialBalance;
    private Boolean status;
    private Long customerId;
}
