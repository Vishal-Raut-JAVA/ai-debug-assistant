package com.vishal.aidebugassistant.controller;

import com.vishal.aidebugassistant.dto.AnalyzeRequest;
import com.vishal.aidebugassistant.dto.AnalyzeResponse;
import com.vishal.aidebugassistant.model.ExceptionRecord;
import com.vishal.aidebugassistant.service.DebugService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * The front door of the API. Every endpoint here just validates input
 * and delegates to DebugService — no business logic lives in this class.
 *
 * Base path: /api/debug
 */
@RestController
@RequestMapping("/api/debug")
@RequiredArgsConstructor
public class DebugController {

    private final DebugService debugService;

    /**
     * POST /api/debug/analyze
     * Body: { "stackTrace": "java.lang.NullPointerException: ..." }
     * Returns the AI's diagnosis and saves it to history.
     */
    @PostMapping("/analyze")
    public ResponseEntity<AnalyzeResponse> analyze(@Valid @RequestBody AnalyzeRequest request) {
        AnalyzeResponse response = debugService.analyze(request.getStackTrace());
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/debug/history
     * Returns every past analyzed exception.
     */
    @GetMapping("/history")
    public ResponseEntity<List<ExceptionRecord>> getHistory() {
        return ResponseEntity.ok(debugService.getAllHistory());
    }

    /**
     * GET /api/debug/history/{id}
     * Returns one specific past record.
     */
    @GetMapping("/history/{id}")
    public ResponseEntity<ExceptionRecord> getById(@PathVariable Long id) {
        return ResponseEntity.ok(debugService.getById(id));
    }

    /**
     * GET /api/debug/history/search?keyword=NullPointer
     * Finds past exceptions matching a keyword in their type.
     */
    @GetMapping("/history/search")
    public ResponseEntity<List<ExceptionRecord>> search(@RequestParam String keyword) {
        return ResponseEntity.ok(debugService.search(keyword));
    }
}
