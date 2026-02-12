package com.test.trestproject.application.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovementDto {
    private Long movementId;
    private LocalDateTime movementDate;
    private Integer movementType;
    private BigDecimal amount;
    private BigDecimal balance;
    private Long accountId;
}
