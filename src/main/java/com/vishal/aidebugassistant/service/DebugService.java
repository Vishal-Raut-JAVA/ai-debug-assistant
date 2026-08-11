package com.vishal.aidebugassistant.service;

import com.vishal.aidebugassistant.dto.AnalyzeResponse;
import com.vishal.aidebugassistant.model.ExceptionRecord;
import com.vishal.aidebugassistant.repository.ExceptionRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * The "business logic" layer. The Controller doesn't talk to Gemini or the
 * database directly — it delegates here. This keeps each class doing ONE job:
 * Controller = HTTP in/out, Service = logic, Repository = persistence.
 */
@Service
@RequiredArgsConstructor
public class DebugService {

    private final GeminiService geminiService;
    private final ExceptionRecordRepository repository;

    /**
     * Full flow: send stack trace to Gemini -> get back type/explanation/fix
     * -> save everything to Postgres -> return a clean response DTO.
     */
    @Transactional
    public AnalyzeResponse analyze(String stackTrace) {
        GeminiService.DebugAnalysis analysis = geminiService.analyzeStackTrace(stackTrace);

        ExceptionRecord record = new ExceptionRecord();
        record.setStackTrace(stackTrace);
        record.setExceptionType(analysis.exceptionType());
        record.setAiExplanation(analysis.explanation());
        record.setAiFix(analysis.fix());
        record.setCreatedAt(LocalDateTime.now());

        ExceptionRecord saved = repository.save(record);

        return new AnalyzeResponse(
                saved.getId(),
                saved.getExceptionType(),
                saved.getAiExplanation(),
                saved.getAiFix(),
                saved.getCreatedAt()
        );
    }

    public List<ExceptionRecord> getAllHistory() {
        return repository.findAll();
    }

    public ExceptionRecord getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No record found with id " + id));
    }

    public List<ExceptionRecord> search(String keyword) {
        return repository.findByExceptionTypeContainingIgnoreCase(keyword);
    }
}
