package com.test.trestproject.application.service.impl;

import com.test.trestproject.application.dto.AccountStatementReportDto;
import com.test.trestproject.application.service.ReportService;
import com.test.trestproject.domain.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ReportServiceImpl implements ReportService {

    private final CustomerRepository customerRepository;
    private final TransactionTemplate transactionTemplate;

    @Override
    public Mono<byte[]> generateAccountStatementReport(Long customerId, String startDate, String endDate) {
        log.info("Generating account statement report for customer: {} from {} to {}", customerId, startDate, endDate);

        return Mono.fromCallable(() ->
            transactionTemplate.execute(status -> {
                status.setRollbackOnly(); // Read-only transaction
                
                // Get report data from SP
                List<AccountStatementReportDto> reportData = customerRepository.getAccountStatementReportSP(
                    customerId, startDate, endDate
                );

                // Generate Excel file
                return generateExcelFile(reportData, customerId);
            })
        )
        .subscribeOn(Schedulers.boundedElastic())
        .doOnSuccess(bytes -> log.info("Successfully generated Excel report with {} bytes", bytes.length))
        .doOnError(error -> log.error("Error generating report: {}", error.getMessage()));
    }

    private byte[] generateExcelFile(List<AccountStatementReportDto> reportData, Long customerId) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            
            Sheet sheet = workbook.createSheet("Account Statement");

            // Create header style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);

            // Create customer info section
            if (!reportData.isEmpty()) {
                AccountStatementReportDto firstRow = reportData.get(0);
                
                Row infoRow1 = sheet.createRow(0);
                infoRow1.createCell(0).setCellValue("Customer ID:");
                infoRow1.createCell(1).setCellValue(customerId);
                
                Row infoRow2 = sheet.createRow(1);
                infoRow2.createCell(0).setCellValue("Customer Name:");
                infoRow2.createCell(1).setCellValue(firstRow.getCustomerName());
                
                Row infoRow3 = sheet.createRow(2);
                infoRow3.createCell(0).setCellValue("Address:");
                infoRow3.createCell(1).setCellValue(firstRow.getAddress());
                
                Row infoRow4 = sheet.createRow(3);
                infoRow4.createCell(0).setCellValue("Phone:");
                infoRow4.createCell(1).setCellValue(firstRow.getPhone());
                
                // Empty row
                sheet.createRow(4);
            }

            // Create header row for movements table
            Row headerRow = sheet.createRow(5);
            String[] headers = {
                "Account Number", "Account Type", "Initial Balance", "Current Balance", 
                "Account Status", "Movement Date", "Movement Type", "Amount", "Balance After"
            };
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Create data rows
            int rowNum = 6;
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            
            for (AccountStatementReportDto data : reportData) {
                Row row = sheet.createRow(rowNum++);
                
                row.createCell(0).setCellValue(data.getAccountNumber());
                row.createCell(1).setCellValue(data.getAccountType());
                row.createCell(2).setCellValue(data.getInitialBalance() != null ? data.getInitialBalance().doubleValue() : 0);
                row.createCell(3).setCellValue(data.getCurrentBalance() != null ? data.getCurrentBalance().doubleValue() : 0);
                row.createCell(4).setCellValue(data.getAccountStatus());
                row.createCell(5).setCellValue(data.getMovementDate() != null ? data.getMovementDate().format(dateFormatter) : "");
                row.createCell(6).setCellValue(data.getMovementType());
                row.createCell(7).setCellValue(data.getAmount() != null ? data.getAmount().doubleValue() : 0);
                row.createCell(8).setCellValue(data.getBalanceAfterMovement() != null ? data.getBalanceAfterMovement().doubleValue() : 0);
            }

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
            
        } catch (Exception e) {
            log.error("Error generating Excel file", e);
            throw new RuntimeException("Failed to generate Excel report", e);
        }
    }
}
