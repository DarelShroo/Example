package com.example.excel.controller;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.io.ByteArrayInputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ReportControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldDownloadExcelWithDataWhenIncludeDataIsTrue() throws Exception {
        byte[] content = performDownload("/api/reports/xlsx?includeData=true");

        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(content))) {
            assertThat(workbook.getSheet("informe")).isNotNull();
            assertThat(workbook.getSheet("informe").getLastRowNum()).isEqualTo(4);
        }
    }

    @Test
    void shouldDownloadExcelWithoutDataWhenIncludeDataIsFalse() throws Exception {
        byte[] content = performDownload("/api/reports/xlsx?includeData=false");

        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(content))) {
            assertThat(workbook.getSheet("informe")).isNotNull();
            assertThat(workbook.getSheet("informe").getLastRowNum()).isEqualTo(1);
        }
    }

    @Test
    void shouldDownloadExcelWithoutParamsAndKeepJwtAuthenticationInAsyncThread() throws Exception {
        byte[] content = performDownload("/api/reports/xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(content))) {
            String generatedBy = workbook.getSheet("informe")
                    .getRow(0)
                    .getCell(1)
                    .getStringCellValue();
            assertThat(generatedBy).isEqualTo("juan");
        }
    }

    private byte[] performDownload(String url) throws Exception {
        MvcResult mvcResult = mockMvc.perform(get(url)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer juan|REPORTS"))
                .andExpect(request().asyncStarted())
                .andReturn();

        MvcResult asyncResult = mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andReturn();

        byte[] content = asyncResult.getResponse().getContentAsByteArray();
        assertThat(content).isNotEmpty();
        return content;
    }
}
