package com.monapp.web;

import com.monapp.domain.DocumentEntity;
import com.monapp.domain.DocumentRepository;
import com.monapp.pdf.PdfExportService;
import com.monapp.web.dto.CreateDocumentRequest;
import com.monapp.web.dto.DocumentResponse;
import jakarta.validation.Valid;
import com.monapp.web.dto.PageResponse;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentRepository repository;
    private final PdfExportService pdfExportService;

    public DocumentController(DocumentRepository repository, PdfExportService pdfExportService) {
        this.repository = repository;
        this.pdfExportService = pdfExportService;
    }

    // @GetMapping
    // public List<DocumentResponse> list() {
    // return repository.findAllByOrderByCreatedAtDesc()
    // .stream()
    // .map(DocumentResponse::from)
    // .toList();
    // }

    @GetMapping
    public PageResponse<DocumentResponse> list(
            @RequestParam(required = false) String query,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<DocumentEntity> page = (query != null && !query.isBlank())
                ? repository.findByTitleContainingIgnoreCase(query.trim(), pageable)
                : repository.findAll(pageable);

        return PageResponse.from(page.map(DocumentResponse::from));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentResponse create(@Valid @RequestBody CreateDocumentRequest request) {
        DocumentEntity saved = repository.save(
                new DocumentEntity(request.title().trim(), request.description()));
        return DocumentResponse.from(saved);
    }

    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        DocumentEntity doc = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document introuvable"));

        byte[] pdfBytes = pdfExportService.generateSamplePdf(doc.getTitle());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment().filename("document-" + id + ".pdf").build());

        return ResponseEntity.ok().headers(headers).body(pdfBytes);
    }
}