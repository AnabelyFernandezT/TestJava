package com.test.trestproject.application.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountStatementReportDto {
    // Customer info
    private String customerName;
    private String address;
    private String phone;
    
    // Account info
    private String accountNumber;
    private String accountType;
    private BigDecimal initialBalance;
    private BigDecimal currentBalance;
    private String accountStatus;
    
    // Movement info
    private LocalDateTime movementDate;
    private String movementType;
    private BigDecimal amount;
    private BigDecimal balanceAfterMovement;
}
