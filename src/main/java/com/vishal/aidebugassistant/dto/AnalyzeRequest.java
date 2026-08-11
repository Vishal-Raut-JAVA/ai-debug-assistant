package com.vishal.aidebugassistant.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * What the client sends us. Kept separate from the ExceptionRecord entity
 * on purpose: the API contract (what callers see) should never be forced
 * to change just because the database schema changes, and vice versa.
 */
@Getter
@Setter
public class AnalyzeRequest {

    @NotBlank(message = "stackTrace must not be empty")
    private String stackTrace;
}
