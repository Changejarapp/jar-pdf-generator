package com.changejar.invoicegenerator.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.changejar.invoicegenerator.exception.PdfGenerationException;
import java.util.List;
import org.junit.jupiter.api.Test;

class PdfServiceTest {

    private final PdfService pdfService = new PdfService();

    @Test
    void generatePdf_withSinglePage_returnsPdfBytes() {
        String html = "<html><body><h1>Hello World</h1></body></html>";

        byte[] result = pdfService.generatePdf(List.of(html));

        assertThat(result).isNotEmpty();
        assertThat(new String(result, 0, 4)).isEqualTo("%PDF");
    }

    @Test
    void generatePdf_withMultiplePages_returnsPdfBytes() {
        List<String> pages = List.of(
                "<html><body><h1>Page 1</h1></body></html>",
                "<html><body><h1>Page 2</h1></body></html>");

        byte[] result = pdfService.generatePdf(pages);

        assertThat(result).isNotEmpty();
        assertThat(new String(result, 0, 4)).isEqualTo("%PDF");
    }

    @Test
    void generatePdf_withStyledHtml_returnsPdfBytes() {
        String html =
                """
                <html>
                  <head>
                    <style>
                      body { font-family: Arial, sans-serif; }
                      h1 { color: #333; }
                      table { border-collapse: collapse; width: 100%; }
                      td, th { border: 1px solid #ccc; padding: 8px; }
                    </style>
                  </head>
                  <body>
                    <h1>Invoice #001</h1>
                    <table>
                      <tr><th>Item</th><th>Amount</th></tr>
                      <tr><td>Widget A</td><td>$100.00</td></tr>
                    </table>
                  </body>
                </html>
                """;

        byte[] result = pdfService.generatePdf(List.of(html));

        assertThat(result).isNotEmpty();
        assertThat(new String(result, 0, 4)).isEqualTo("%PDF");
    }

    @Test
    void generatePdf_withEmptyHtml_stillReturnsBytes() {
        byte[] result = pdfService.generatePdf(List.of("<html><body></body></html>"));

        assertThat(result).isNotEmpty();
    }
}
