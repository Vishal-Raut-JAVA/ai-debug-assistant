package com.vishal.aidebugassistant.repository;

import com.vishal.aidebugassistant.model.ExceptionRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Extending JpaRepository gives us save(), findById(), findAll(), delete() etc.
 * for free — no SQL written by hand. Spring Data generates the implementation
 * at runtime just from the method name below (this is called a "derived query").
 */
public interface ExceptionRecordRepository extends JpaRepository<ExceptionRecord, Long> {

    // Finds past records whose exceptionType contains the given keyword (case-insensitive).
    // Powers: GET /api/debug/history/search?keyword=NullPointerException
    List<ExceptionRecord> findByExceptionTypeContainingIgnoreCase(String keyword);
}
