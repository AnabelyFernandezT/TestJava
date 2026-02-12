package com.test.trestproject.application.service.impl;

import com.test.trestproject.application.dto.CreateMovementRequest;
import com.test.trestproject.application.dto.GenericResponse;
import com.test.trestproject.domain.repository.MovementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.transaction.support.TransactionTemplate;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MovementServiceImplTest {

    @Mock
    private MovementRepository movementRepository;

    @Mock
    private TransactionTemplate transactionTemplate;

    @InjectMocks
    private MovementServiceImpl movementServiceImpl;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateMovementSuccess() {
        CreateMovementRequest request = new CreateMovementRequest();
        request.setAccountId(1L);
        request.setMovementType(1); // Ejemplo: 1 = DEPOSIT
        request.setAmount(new java.math.BigDecimal("100.0"));

        GenericResponse response = new GenericResponse();
        response.setSuccess(true);
        response.setMessage("Movement created successfully");

        when(transactionTemplate.execute(any())).thenReturn(response);
        when(movementRepository.insertMovementSP(anyLong(), anyInt(), any())).thenReturn(response);

        Mono<GenericResponse> result = movementServiceImpl.createMovement(request);
        GenericResponse actual = result.block();

        assertNotNull(actual);
        assertTrue(actual.getSuccess());
        assertEquals("Movement created successfully", actual.getMessage());
    }

    @Test
    void testCreateMovementError() {
        CreateMovementRequest request = new CreateMovementRequest();
        request.setAccountId(1L);
        request.setMovementType(2); // Ejemplo: 2 = WITHDRAW
        request.setAmount(new java.math.BigDecimal("50.0"));

        when(transactionTemplate.execute(any())).thenThrow(new RuntimeException("DB error"));
        // No es necesario mockear movementRepository en este caso

        Mono<GenericResponse> result = movementServiceImpl.createMovement(request);
        assertThrows(RuntimeException.class, result::block);
    }
}
