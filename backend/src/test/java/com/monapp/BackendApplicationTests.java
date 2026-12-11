package com.monapp;

import com.monapp.pdf.PdfExportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class BackendApplicationTests {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PdfExportService pdfExportService;

    @Test
    void contextLoadsAndFlywayMigrationApplied() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM documents", Integer.class);
        assertThat(count).isZero();
    }

    @Test
    void shouldGenerateValidPdfHeader() {
        byte[] pdfBytes = pdfExportService.generateSamplePdf("Test Walking Skeleton");

        assertThat(pdfBytes).isNotEmpty();
        String header = new String(pdfBytes, 0, 4, StandardCharsets.US_ASCII);
        assertThat(header).isEqualTo("%PDF");
    }
}