package com.vishal.aidebugassistant.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * What we send back to the client: the AI's diagnosis, in a shape
 * that's easy for a frontend (or Postman) to consume.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AnalyzeResponse {

    private Long id;
    private String exceptionType;
    private String explanation;
    private String suggestedFix;
    private LocalDateTime analyzedAt;
}
