package com.monapp.pdf;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
public class PdfExportService {

    public byte[] generateSamplePdf(String title) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                Document document = new Document()) {

            PdfWriter.getInstance(document, outputStream);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            document.add(new Paragraph(title, titleFont));
            document.add(new Paragraph("Document généré avec OpenPDF et Spring Boot 3 (Java 21)."));

            document.close();
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Erreur lors de la génération du PDF", e);
        }
    }
}