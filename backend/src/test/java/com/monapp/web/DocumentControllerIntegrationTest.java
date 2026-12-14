package com.monapp.web;

import com.monapp.AbstractIntegrationTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.monapp.domain.DocumentRepository;
import com.monapp.web.dto.CreateDocumentRequest;
import com.monapp.web.dto.DocumentResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class DocumentControllerIntegrationTest extends AbstractIntegrationTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private DocumentRepository documentRepository;

        @BeforeEach
        void setUp() {
                documentRepository.deleteAll();
        }

        @Test
        void shouldCreateListAndDownloadPdf() throws Exception {
                CreateDocumentRequest request = new CreateDocumentRequest(
                                "Rapport d'audit Q4",
                                "Synthèse complète des résultats");

                // 1. Création via POST /api/documents
                MvcResult createResult = mockMvc.perform(post("/api/documents")
                                .with(jwt())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").isNumber())
                                .andExpect(jsonPath("$.title").value("Rapport d'audit Q4"))
                                .andExpect(jsonPath("$.description").value("Synthèse complète des résultats"))
                                .andExpect(jsonPath("$.status").value("DRAFT"))
                                .andReturn();

                DocumentResponse created = objectMapper.readValue(
                                createResult.getResponse().getContentAsString(StandardCharsets.UTF_8),
                                DocumentResponse.class);

                // 2. Récupération de la liste via GET /api/documents
                mockMvc.perform(get("/api/documents")
                                .with(jwt()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.content", hasSize(1)))
                                .andExpect(jsonPath("$.content[0].id").value(created.id()))
                                .andExpect(jsonPath("$.content[0].title").value("Rapport d'audit Q4"));

                // 3. Téléchargement du PDF via GET /api/documents/{id}/pdf
                MvcResult pdfResult = mockMvc.perform(get("/api/documents/{id}/pdf", created.id())
                                .with(jwt()))
                                .andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                                .andExpect(header().string(
                                                HttpHeaders.CONTENT_DISPOSITION,
                                                containsString("document-" + created.id() + ".pdf")))
                                .andReturn();

                byte[] pdfBytes = pdfResult.getResponse().getContentAsByteArray();
                assertThat(pdfBytes).isNotEmpty();
                assertThat(new String(pdfBytes, 0, 4, StandardCharsets.US_ASCII)).isEqualTo("%PDF");
        }

        @Test
        void shouldReturnBadRequestWhenTitleIsBlank() throws Exception {
                CreateDocumentRequest invalidRequest = new CreateDocumentRequest("   ", "Description");

                mockMvc.perform(post("/api/documents")
                                .with(jwt())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(invalidRequest)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void shouldReturnNotFoundWhenPdfDocumentDoesNotExist() throws Exception {
                mockMvc.perform(get("/api/documents/{id}/pdf", 99999L)
                                .with(jwt()))
                                .andExpect(status().isNotFound());
        }
}
