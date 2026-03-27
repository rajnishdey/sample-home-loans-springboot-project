package com.summithomeloans.loan.api.dto;

import com.summithomeloans.loan.api.entity.LoanStatus;
import com.summithomeloans.loan.api.entity.PropertyType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LoanApplicationResponse(
        Long id,
        String applicationNumber,
        String borrowerName,
        String borrowerEmail,
        BigDecimal loanAmount,
        BigDecimal propertyValue,
        BigDecimal annualIncome,
        Integer creditScore,
        PropertyType propertyType,
        LoanStatus status,
        String decisionNotes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
