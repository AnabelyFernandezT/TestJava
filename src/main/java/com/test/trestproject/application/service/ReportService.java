package com.test.trestproject.application.service;

import reactor.core.publisher.Mono;

public interface ReportService {
    Mono<byte[]> generateAccountStatementReport(Long customerId, String startDate, String endDate);
}
