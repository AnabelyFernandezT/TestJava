package com.test.trestproject.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.test.trestproject.application.dto.AccountStatementReportDto;
import com.test.trestproject.application.dto.GenericResponse;
import com.test.trestproject.domain.entity.Customer;


import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Procedure(name = "GetAllCustomers")
    List<Customer> getAllCustomersSP();

    @Procedure(name = "GetCustomerById")
    Optional<Customer> getCustomerByIdSP(@Param("customerId") Long customerId);

    @Procedure(name = "CreateCustomer")
    GenericResponse createCustomerSP(
        @Param("name") String name,
        @Param("address") String address,
        @Param("phone") String phone,
        @Param("password") String password
    );

        @Procedure(name = "UpdateCustomer")
    GenericResponse updateCustomerSP(
        @Param("customerId") Long customerId,
        @Param("name") String name,
        @Param("address") String address,
        @Param("phone") String phone,
        @Param("password") String password
    );

    @Procedure(name = "DeleteCustomer")
    GenericResponse deleteCustomerSP(@Param("customerId") Long customerId);

    @Procedure(name = "GetAccountStatementReport")
    List<AccountStatementReportDto> getAccountStatementReportSP(
        @Param("customer_id") Long customerId,
        @Param("start_date") String startDate,
        @Param("end_date") String endDate
    );

}
