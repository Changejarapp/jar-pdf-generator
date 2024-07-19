package com.changejar.invoicegenerator.controller;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.changejar.invoicegenerator.exception.PdfGenerationException;
import com.changejar.invoicegenerator.service.PdfService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PdfController.class)
class PdfControllerTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private PdfService pdfService;

    @Test
    void generatePdf_withValidRequest_returnsPdf() throws Exception {
        byte[] fakePdf = "%PDF-1.4 fake".getBytes();
        when(pdfService.generatePdf(anyList())).thenReturn(fakePdf);

        mockMvc.perform(post("/api/v1/pdf")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pages\":[\"<html><body>Hello</body></html>\"]}"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"document.pdf\""));
    }

    @Test
    void generatePdf_withEmptyPages_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/pdf")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pages\":[]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void generatePdf_withMissingPages_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/pdf")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void generatePdfFromRawHtml_withValidHtml_returnsPdf() throws Exception {
        byte[] fakePdf = "%PDF-1.4 fake".getBytes();
        when(pdfService.generatePdf(anyList())).thenReturn(fakePdf);

        mockMvc.perform(post("/api/v1/pdf/raw")
                        .contentType(MediaType.TEXT_HTML)
                        .content("<html><body>Hello</body></html>"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
    }

    @Test
    void generatePdf_whenServiceFails_returnsInternalServerError() throws Exception {
        when(pdfService.generatePdf(anyList()))
                .thenThrow(new PdfGenerationException("iText error", new RuntimeException()));

        mockMvc.perform(post("/api/v1/pdf")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pages\":[\"<html><body>Hello</body></html>\"]}"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void generatePdf_withMultiplePages_returnsPdf() throws Exception {
        byte[] fakePdf = "%PDF-1.4 fake".getBytes();
        when(pdfService.generatePdf(anyList())).thenReturn(fakePdf);

        mockMvc.perform(post("/api/v1/pdf")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "pages": [
                                    "<html><body><h1>Page 1</h1></body></html>",
                                    "<html><body><h1>Page 2</h1></body></html>"
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
    }
}
