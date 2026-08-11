package com.vishal.aidebugassistant;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vishal.aidebugassistant.controller.DebugController;
import com.vishal.aidebugassistant.dto.AnalyzeRequest;
import com.vishal.aidebugassistant.dto.AnalyzeResponse;
import com.vishal.aidebugassistant.service.DebugService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * WebMvcTest loads ONLY the web layer (controller + validation), not the
 * whole Spring context, and not a real database or Gemini call. We mock
 * DebugService so this test runs in milliseconds and never hits the network.
 */
@WebMvcTest(DebugController.class)
class DebugControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DebugService debugService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void analyze_returnsOkAndBody_whenStackTraceIsValid() throws Exception {
        AnalyzeResponse mockResponse = new AnalyzeResponse(
                1L,
                "java.lang.NullPointerException",
                "The 'user' object was never initialized before calling .getName().",
                "Add a null check or initialize 'user' with Optional.ofNullable(...).",
                LocalDateTime.now()
        );
        when(debugService.analyze(anyString())).thenReturn(mockResponse);

        AnalyzeRequest request = new AnalyzeRequest();
        request.setStackTrace("java.lang.NullPointerException: Cannot invoke \"User.getName()\"");

        mockMvc.perform(post("/api/debug/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exceptionType").value("java.lang.NullPointerException"))
                .andExpect(jsonPath("$.suggestedFix").exists());
    }

    @Test
    void analyze_returnsBadRequest_whenStackTraceIsBlank() throws Exception {
        AnalyzeRequest request = new AnalyzeRequest();
        request.setStackTrace(""); // invalid: fails @NotBlank

        mockMvc.perform(post("/api/debug/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
