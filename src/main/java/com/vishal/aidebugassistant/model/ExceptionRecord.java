package com.vishal.aidebugassistant.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Represents one row in the "exception_records" table.
 * Every time someone submits a stack trace, we save the trace itself
 * plus what Gemini said about it. This is what powers the "history/search"
 * feature so repeated errors don't need a fresh AI call.
 */
@Entity
@Table(name = "exception_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ExceptionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The raw stack trace the user pasted in. Can be long, so TEXT not VARCHAR.
    @Column(columnDefinition = "TEXT", nullable = false)
    private String stackTrace;

    // A short label Gemini gives us, e.g. "NullPointerException", used for fast searching.
    @Column(length = 255)
    private String exceptionType;

    @Column(columnDefinition = "TEXT")
    private String aiExplanation;

    @Column(columnDefinition = "TEXT")
    private String aiFix;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
