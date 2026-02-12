package com.test.trestproject.domain.repository;

import com.test.trestproject.application.dto.GenericResponse;
import com.test.trestproject.domain.entity.Movement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface MovementRepository extends JpaRepository<Movement, Long> {

    @Procedure(name = "InsertMovement")
    GenericResponse insertMovementSP(
        @Param("account_id") Long accountId,
        @Param("movement_type") Integer movementType,
        @Param("amount") BigDecimal amount
    );
}
