package com.changejar.invoicegenerator.model;

import java.time.Instant;
import java.util.Map;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ErrorResponse {

    private int status;
    private String message;
    private Map<String, String> errors;

    @Builder.Default
    private Instant timestamp = Instant.now();
}
