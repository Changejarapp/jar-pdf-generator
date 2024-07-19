package com.changejar.invoicegenerator.model;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Data;

@Data
public class PdfRequest {

    @NotEmpty(message = "pages must not be empty")
    private List<@NotEmpty(message = "page HTML must not be blank") String> pages;
}
