package com.example.excel.repository;

import com.example.excel.model.ReportRow;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Repository
public class ReportRepository {

    public List<ReportRow> findMonthlySummary(Boolean includeData) {
        if (Boolean.FALSE.equals(includeData)) {
            return Collections.emptyList();
        }

        return List.of(
                new ReportRow(1L, "Acme Corp", new BigDecimal("1120.50"), LocalDate.of(2024, 12, 3)),
                new ReportRow(2L, "Globex", new BigDecimal("980.00"), LocalDate.of(2024, 12, 7)),
                new ReportRow(3L, "Initech", new BigDecimal("400.99"), LocalDate.of(2024, 12, 11))
        );
    }
}
