package com.test.trestproject.application.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateMovementRequest {
    private Long accountId;
    private Integer movementType;
    private BigDecimal amount;
}
