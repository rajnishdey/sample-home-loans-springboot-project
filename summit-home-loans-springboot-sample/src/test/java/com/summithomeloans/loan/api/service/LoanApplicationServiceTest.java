package com.summithomeloans.loan.api.service;

import com.summithomeloans.loan.api.dto.LoanApplicationRequest;
import com.summithomeloans.loan.api.dto.LoanStatusUpdateRequest;
import com.summithomeloans.loan.api.entity.LoanApplication;
import com.summithomeloans.loan.api.entity.LoanStatus;
import com.summithomeloans.loan.api.entity.PropertyType;
import com.summithomeloans.loan.api.exception.DuplicateResourceException;
import com.summithomeloans.loan.api.exception.InvalidStateTransitionException;
import com.summithomeloans.loan.api.exception.ResourceNotFoundException;
import com.summithomeloans.loan.api.repository.LoanApplicationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanApplicationServiceTest {

    @Mock
    private LoanApplicationRepository repository;

    @InjectMocks
    private LoanApplicationService service;

    @Test
    void shouldCreateLoanApplication() {
        LoanApplicationRequest request = new LoanApplicationRequest(
                "Jamie Brooks",
                "jamie@example.com",
                BigDecimal.valueOf(250000),
                BigDecimal.valueOf(330000),
                BigDecimal.valueOf(110000),
                725,
                PropertyType.PRIMARY_RESIDENCE
        );

        when(repository.existsByBorrowerEmailIgnoreCase("jamie@example.com")).thenReturn(false);
        when(repository.save(any(LoanApplication.class))).thenAnswer(invocation -> {
            LoanApplication entity = invocation.getArgument(0);
            entity.setId(11L);
            entity.setCreatedAt(LocalDateTime.now());
            entity.setUpdatedAt(LocalDateTime.now());
            return entity;
        });

        var response = service.create(request);

        ArgumentCaptor<LoanApplication> captor = ArgumentCaptor.forClass(LoanApplication.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(LoanStatus.SUBMITTED);
        assertThat(response.id()).isEqualTo(11L);
        assertThat(response.applicationNumber()).startsWith("SHL-");
    }

    @Test
    void shouldRejectDuplicateBorrowerEmail() {
        LoanApplicationRequest request = new LoanApplicationRequest(
                "Jamie Brooks",
                "jamie@example.com",
                BigDecimal.valueOf(250000),
                BigDecimal.valueOf(330000),
                BigDecimal.valueOf(110000),
                725,
                PropertyType.PRIMARY_RESIDENCE
        );

        when(repository.existsByBorrowerEmailIgnoreCase("jamie@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("jamie@example.com");
    }

    @Test
    void shouldRejectInvalidStatusTransition() {
        LoanApplication application = buildEntity();
        application.setStatus(LoanStatus.APPROVED);
        when(repository.findById(1L)).thenReturn(Optional.of(application));

        assertThatThrownBy(() -> service.updateStatus(1L, new LoanStatusUpdateRequest(LoanStatus.REJECTED, "late change")))
                .isInstanceOf(InvalidStateTransitionException.class)
                .hasMessageContaining("Cannot move");
    }

    @Test
    void shouldThrowWhenApplicationMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    private LoanApplication buildEntity() {
        LoanApplication entity = new LoanApplication();
        entity.setId(1L);
        entity.setApplicationNumber("SHL-2026-1001");
        entity.setBorrowerName("Alicia Carter");
        entity.setBorrowerEmail("alicia@example.com");
        entity.setLoanAmount(BigDecimal.valueOf(300000));
        entity.setPropertyValue(BigDecimal.valueOf(400000));
        entity.setAnnualIncome(BigDecimal.valueOf(120000));
        entity.setCreditScore(730);
        entity.setPropertyType(PropertyType.PRIMARY_RESIDENCE);
        entity.setStatus(LoanStatus.UNDER_REVIEW);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        return entity;
    }
}
