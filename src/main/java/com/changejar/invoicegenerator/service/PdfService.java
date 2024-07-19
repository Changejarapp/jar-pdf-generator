package com.changejar.invoicegenerator.service;

import com.changejar.invoicegenerator.exception.PdfGenerationException;
import com.itextpdf.html2pdf.HtmlConverter;
import java.io.ByteArrayOutputStream;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PdfService {

    private static final Logger log = LoggerFactory.getLogger(PdfService.class);
    private static final String PAGE_SEPARATOR =
            "<div style=\"page-break-before: always;\"></div>";

    public byte[] generatePdf(List<String> pages) {
        log.info("Generating PDF from {} page(s)", pages.size());
        try {
            String content = String.join(PAGE_SEPARATOR, pages);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            HtmlConverter.convertToPdf(content, outputStream);
            byte[] pdf = outputStream.toByteArray();
            log.info("PDF generated successfully, size={} bytes", pdf.length);
            return pdf;
        } catch (Exception e) {
            throw new PdfGenerationException("Failed to generate PDF: " + e.getMessage(), e);
        }
    }
}
