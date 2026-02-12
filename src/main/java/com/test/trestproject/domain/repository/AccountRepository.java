package com.test.trestproject.domain.repository;

import com.test.trestproject.application.dto.GenericResponse;
import com.test.trestproject.domain.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    @Procedure(name = "InsertAccount")
    GenericResponse insertAccountSP(
        @Param("account_number") String accountNumber,
        @Param("account_type") Integer accountType,
        @Param("initial_balance") BigDecimal initialBalance,
        @Param("customer_id") Long customerId
    );
}
