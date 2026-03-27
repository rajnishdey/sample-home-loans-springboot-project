package com.summithomeloans.loan.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.summithomeloans.loan.api.dto.LoanApplicationRequest;
import com.summithomeloans.loan.api.dto.LoanApplicationResponse;
import com.summithomeloans.loan.api.dto.LoanStatusUpdateRequest;
import com.summithomeloans.loan.api.entity.LoanStatus;
import com.summithomeloans.loan.api.entity.PropertyType;
import com.summithomeloans.loan.api.exception.GlobalExceptionHandler;
import com.summithomeloans.loan.api.exception.InvalidStateTransitionException;
import com.summithomeloans.loan.api.exception.ResourceNotFoundException;
import com.summithomeloans.loan.api.service.LoanApplicationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = LoanApplicationController.class)
@Import(GlobalExceptionHandler.class)
class LoanApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LoanApplicationService service;

    @Test
    void shouldListApplications() throws Exception {
        when(service.findAll()).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/loan-applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].applicationNumber").value("SHL-2026-1001"));
    }

    @Test
    void shouldCreateApplication() throws Exception {
        LoanApplicationRequest request = new LoanApplicationRequest(
                "Jamie Brooks",
                "jamie@example.com",
                BigDecimal.valueOf(250000),
                BigDecimal.valueOf(330000),
                BigDecimal.valueOf(110000),
                725,
                PropertyType.PRIMARY_RESIDENCE
        );

        when(service.create(any(LoanApplicationRequest.class))).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/loan-applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"));
    }

    @Test
    void shouldReturnBadRequestForValidationFailure() throws Exception {
        LoanApplicationRequest request = new LoanApplicationRequest(
                "",
                "bad-email",
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                200,
                null
        );

        mockMvc.perform(post("/api/loan-applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").isArray());
    }

    @Test
    void shouldReturnNotFound() throws Exception {
        when(service.findById(9L)).thenThrow(new ResourceNotFoundException("Loan application not found for id 9"));

        mockMvc.perform(get("/api/loan-applications/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Loan application not found for id 9"));
    }

    @Test
    void shouldReturnConflictForInvalidTransition() throws Exception {
        when(service.updateStatus(eq(1L), any(LoanStatusUpdateRequest.class)))
                .thenThrow(new InvalidStateTransitionException("Cannot move application"));

        LoanStatusUpdateRequest request = new LoanStatusUpdateRequest(LoanStatus.APPROVED, "clear to close");

        mockMvc.perform(patch("/api/loan-applications/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    private LoanApplicationResponse sampleResponse() {
        return new LoanApplicationResponse(
                1L,
                "SHL-2026-1001",
                "Alicia Carter",
                "alicia@example.com",
                BigDecimal.valueOf(325000),
                BigDecimal.valueOf(430000),
                BigDecimal.valueOf(145000),
                741,
                PropertyType.PRIMARY_RESIDENCE,
                LoanStatus.UNDER_REVIEW,
                "Income verification pending",
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }
}
