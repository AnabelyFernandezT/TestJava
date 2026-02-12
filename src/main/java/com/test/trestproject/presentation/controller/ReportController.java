package com.test.trestproject.presentation.controller;

import com.test.trestproject.application.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@Tag(name = "Report", description = "Report generation APIs")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/{clientId}")
    @Operation(
        summary = "Generate account statement report",
        description = "Generates an Excel report with account statement for a customer within a date range"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully generated report"),
        @ApiResponse(responseCode = "404", description = "Customer not found"),
        @ApiResponse(responseCode = "400", description = "Invalid date format"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public Mono<ResponseEntity<byte[]>> generateAccountStatementReport(
        @Parameter(description = "Customer ID", required = true)
        @PathVariable("clientId") Long clientId,
        
        @Parameter(description = "Start date (format: yyyy-MM-dd)", required = true, example = "2026-01-01")
        @RequestParam("startDate") String startDate,
        
        @Parameter(description = "End date (format: yyyy-MM-dd)", required = true, example = "2026-12-31")
        @RequestParam("endDate") String endDate
    ) {
        return reportService.generateAccountStatementReport(clientId, startDate, endDate)
            .map(excelBytes -> {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
                headers.setContentDispositionFormData("attachment", 
                    String.format("account_statement_customer_%d.xlsx", clientId));
                headers.setContentLength(excelBytes.length);
                
                return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
            });
    }
}
