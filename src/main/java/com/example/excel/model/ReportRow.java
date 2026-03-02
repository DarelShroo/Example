package com.example.excel.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReportRow(Long id, String customer, BigDecimal amount, LocalDate operationDate) {
}
