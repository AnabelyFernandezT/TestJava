package com.test.trestproject.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
//@Table(name = "Customer")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@NamedStoredProcedureQueries({
        @NamedStoredProcedureQuery(
                name = "GetAllCustomers",
                procedureName = "sp_GetAllCustomers",
                resultClasses = Customer.class
        ),
        @NamedStoredProcedureQuery(
                name = "GetCustomerById",
                procedureName = "sp_GetCustomerById",
                parameters = {
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "customerId", type = Long.class)
                },
                resultClasses = Customer.class
        ),
        @NamedStoredProcedureQuery(
                name = "CreateCustomer",
                procedureName = "sp_CreateCustomer",
                parameters = {
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "name", type = String.class),
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "address", type = String.class),
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "phone", type = String.class),
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "password", type = String.class)
                },
                resultSetMappings = "GenericResponseMapping"
        ),
        @NamedStoredProcedureQuery(
                name = "UpdateCustomer",
                procedureName = "sp_UpdateCustomer",
                parameters = {
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "customerId", type = Long.class),
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "name", type = String.class),
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "address", type = String.class),
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "phone", type = String.class),
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "password", type = String.class)
                },
                resultSetMappings = "GenericResponseMapping"
        ),
        @NamedStoredProcedureQuery(
                name = "DeleteCustomer",
                procedureName = "sp_DeleteCustomer",
                parameters = {
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "customerId", type = Long.class)
                },
                resultSetMappings = "GenericResponseMapping"
        ),
        @NamedStoredProcedureQuery(
                name = "GetAccountStatementReport",
                procedureName = "usp_GetAccountStatementReport",
                parameters = {
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "customer_id", type = Long.class),
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "start_date", type = String.class),
                        @StoredProcedureParameter(mode = ParameterMode.IN, name = "end_date", type = String.class)
                },
                resultSetMappings = "AccountStatementReportMapping"
        )
})
@SqlResultSetMapping(
        name = "GenericResponseMapping",
        classes = @ConstructorResult(
                targetClass = com.test.trestproject.application.dto.GenericResponse.class,
                columns = {
                        @ColumnResult(name = "message", type = String.class),
                        @ColumnResult(name = "success", type = Boolean.class)
                }
        )
)
@SqlResultSetMapping(
        name = "AccountStatementReportMapping",
        classes = @ConstructorResult(
                targetClass = com.test.trestproject.application.dto.AccountStatementReportDto.class,
                columns = {
                        @ColumnResult(name = "customer_name", type = String.class),
                        @ColumnResult(name = "address", type = String.class),
                        @ColumnResult(name = "phone", type = String.class),
                        @ColumnResult(name = "account_number", type = String.class),
                        @ColumnResult(name = "account_type", type = String.class),
                        @ColumnResult(name = "initial_balance", type = BigDecimal.class),
                        @ColumnResult(name = "current_balance", type = BigDecimal.class),
                        @ColumnResult(name = "account_status", type = String.class),
                        @ColumnResult(name = "movement_date", type = LocalDateTime.class),
                        @ColumnResult(name = "movement_type", type = String.class),
                        @ColumnResult(name = "amount", type = BigDecimal.class),
                        @ColumnResult(name = "balance_after_movement", type = BigDecimal.class)
                }
        )
)
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long customerId;

    private String name;
    private String address;
    private String phone;
    private String password;
    private Boolean status;
}
