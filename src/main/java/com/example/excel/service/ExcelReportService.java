package com.example.excel.service;

import com.example.excel.model.ReportRow;
import com.example.excel.repository.ReportRepository;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExcelReportService {

    private final ReportRepository reportRepository;

    public ExcelReportService(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    public void writeReport(OutputStream outputStream, Boolean includeData) throws IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String generatedBy = authentication != null ? authentication.getName() : "anonymous";

        List<ReportRow> rows = reportRepository.findMonthlySummary(includeData);

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("informe");
            int rowIndex = 0;

            Row metadataRow = sheet.createRow(rowIndex++);
            metadataRow.createCell(0).setCellValue("Generado por");
            metadataRow.createCell(1).setCellValue(generatedBy);
            metadataRow.createCell(2).setCellValue("Fecha");
            metadataRow.createCell(3).setCellValue(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

            Row header = sheet.createRow(rowIndex++);
            header.createCell(0).setCellValue("ID");
            header.createCell(1).setCellValue("Cliente");
            header.createCell(2).setCellValue("Importe");
            header.createCell(3).setCellValue("Fecha Operación");

            for (ReportRow reportRow : rows) {
                Row row = sheet.createRow(rowIndex++);
                Cell idCell = row.createCell(0);
                idCell.setCellValue(reportRow.id());
                row.createCell(1).setCellValue(reportRow.customer());
                row.createCell(2).setCellValue(reportRow.amount().doubleValue());
                row.createCell(3).setCellValue(reportRow.operationDate().toString());
            }

            for (int i = 0; i < 4; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            outputStream.flush();
        }
    }
}
