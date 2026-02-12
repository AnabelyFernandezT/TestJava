package com.test.trestproject.domain.entity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
@Entity
//@Table(name = "Account")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@NamedStoredProcedureQueries({
        @NamedStoredProcedureQuery(
                name = "InsertAccount",
                procedureName = "usp_InsertAccount",
                parameters = {
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "account_number", type = String.class),
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "account_type", type = Integer.class),
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "initial_balance", type = BigDecimal.class),
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "customer_id", type = Long.class)
                },
                resultSetMappings = "GenericResponseMapping"
        )
})
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long accountId;

    @Column(unique = true, nullable = false)
    private String accountNumber;

    private Integer accountType; 

    private BigDecimal initialBalance;

    private Boolean status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
}
