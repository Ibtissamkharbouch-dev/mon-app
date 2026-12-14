package com.monapp;

import com.monapp.pdf.PdfExportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class BackendApplicationTests extends AbstractIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PdfExportService pdfExportService;

    @Test
    void contextLoadsAndFlywayMigrationApplied() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM documents", Integer.class);
        assertThat(count).isNotNull();
    }

    @Test
    void shouldGenerateValidPdfHeader() {
        byte[] pdfBytes = pdfExportService.generateSamplePdf("Test Walking Skeleton");
        assertThat(pdfBytes).isNotEmpty();
        assertThat(new String(pdfBytes, 0, 4, StandardCharsets.US_ASCII)).isEqualTo("%PDF");
    }
}