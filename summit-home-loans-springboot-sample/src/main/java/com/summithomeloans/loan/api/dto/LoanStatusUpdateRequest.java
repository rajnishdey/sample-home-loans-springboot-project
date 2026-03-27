package com.summithomeloans.loan.api.dto;

import com.summithomeloans.loan.api.entity.LoanStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LoanStatusUpdateRequest(
        @NotNull(message = "Status is required")
        LoanStatus status,

        @Size(max = 500, message = "Decision notes must be at most 500 characters")
        String decisionNotes
) {
}
