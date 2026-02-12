package com.test.trestproject.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
//@Table(name = "Movement")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@NamedStoredProcedureQueries({
        @NamedStoredProcedureQuery(
                name = "InsertMovement",
                procedureName = "usp_InsertMovement",
                parameters = {
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "account_id", type = Long.class),
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "movement_type", type = Integer.class),
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "amount", type = BigDecimal.class)
                },
                resultSetMappings = "GenericResponseMapping"
        )
})
public class Movement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long movementId;

    private LocalDateTime movementDate;

    private Integer movementType; // DEBIT / CREDIT

    private BigDecimal amount;

    private BigDecimal balance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @PrePersist
    void onCreate() {
        this.movementDate = LocalDateTime.now();
    }
}
