package com.summithomeloans.loan.api.dto;

import com.summithomeloans.loan.api.entity.PropertyType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record LoanApplicationRequest(
        @NotBlank(message = "Borrower name is required")
        @Size(max = 120, message = "Borrower name must be at most 120 characters")
        String borrowerName,

        @NotBlank(message = "Borrower email is required")
        @Email(message = "Borrower email must be valid")
        @Size(max = 120, message = "Borrower email must be at most 120 characters")
        String borrowerEmail,

        @NotNull(message = "Loan amount is required")
        @DecimalMin(value = "1000.00", message = "Loan amount must be at least 1000.00")
        BigDecimal loanAmount,

        @NotNull(message = "Property value is required")
        @DecimalMin(value = "1000.00", message = "Property value must be at least 1000.00")
        BigDecimal propertyValue,

        @NotNull(message = "Annual income is required")
        @DecimalMin(value = "1.00", message = "Annual income must be greater than zero")
        BigDecimal annualIncome,

        @NotNull(message = "Credit score is required")
        @Min(value = 300, message = "Credit score must be at least 300")
        @Max(value = 850, message = "Credit score must be at most 850")
        Integer creditScore,

        @NotNull(message = "Property type is required")
        PropertyType propertyType
) {
}
