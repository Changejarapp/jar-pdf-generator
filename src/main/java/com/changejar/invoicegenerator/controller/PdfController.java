package com.changejar.invoicegenerator.controller;

import com.changejar.invoicegenerator.model.PdfRequest;
import com.changejar.invoicegenerator.service.PdfService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/pdf")
public class PdfController {

    private final PdfService pdfService;

    public PdfController(PdfService pdfService) {
        this.pdfService = pdfService;
    }

    /**
     * Accepts a JSON body with one or more HTML pages and returns a multi-page PDF.
     *
     * <p>Request body: {@code {"pages": ["<html>...</html>", "<html>...</html>"]}}
     */
    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> generatePdf(@Valid @RequestBody PdfRequest request) {
        byte[] pdf = pdfService.generatePdf(request.getPages());
        return pdfResponse(pdf, "document.pdf");
    }

    /**
     * Accepts raw HTML as the request body (Content-Type: text/html) and returns a single-page
     * PDF.
     */
    @PostMapping(
            path = "/raw",
            consumes = MediaType.TEXT_HTML_VALUE,
            produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> generatePdfFromRawHtml(@RequestBody String html) {
        byte[] pdf = pdfService.generatePdf(List.of(html));
        return pdfResponse(pdf, "document.pdf");
    }

    private ResponseEntity<byte[]> pdfResponse(byte[] pdf, String filename) {
        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(pdf.length)
                .body(pdf);
    }
}
