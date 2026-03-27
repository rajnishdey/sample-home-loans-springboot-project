package com.summithomeloans.loan.api.service;

import com.summithomeloans.loan.api.dto.LoanApplicationRequest;
import com.summithomeloans.loan.api.dto.LoanApplicationResponse;
import com.summithomeloans.loan.api.dto.LoanStatusUpdateRequest;
import com.summithomeloans.loan.api.entity.LoanApplication;
import com.summithomeloans.loan.api.entity.LoanStatus;
import com.summithomeloans.loan.api.exception.DuplicateResourceException;
import com.summithomeloans.loan.api.exception.InvalidStateTransitionException;
import com.summithomeloans.loan.api.exception.ResourceNotFoundException;
import com.summithomeloans.loan.api.repository.LoanApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
@Transactional
public class LoanApplicationService {

    private static final AtomicLong APPLICATION_SEQUENCE = new AtomicLong(2000L);

    private static final Map<LoanStatus, List<LoanStatus>> ALLOWED_TRANSITIONS = Map.of(
            LoanStatus.SUBMITTED, List.of(LoanStatus.UNDER_REVIEW, LoanStatus.CANCELLED),
            LoanStatus.UNDER_REVIEW, List.of(LoanStatus.APPROVED, LoanStatus.REJECTED, LoanStatus.CANCELLED),
            LoanStatus.APPROVED, List.of(),
            LoanStatus.REJECTED, List.of(),
            LoanStatus.CANCELLED, List.of()
    );

    private final LoanApplicationRepository repository;

    public LoanApplicationService(LoanApplicationRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<LoanApplicationResponse> findAll() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LoanApplicationResponse findById(Long id) {
        return toResponse(getExisting(id));
    }

    public LoanApplicationResponse create(LoanApplicationRequest request) {
        String normalizedEmail = request.borrowerEmail().trim().toLowerCase();

        if (repository.existsByBorrowerEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("A loan application already exists for borrower email " + normalizedEmail);
        }

        if (request.loanAmount().compareTo(request.propertyValue()) > 0) {
            throw new InvalidStateTransitionException("Loan amount cannot exceed property value");
        }

        LoanApplication entity = new LoanApplication();
        entity.setApplicationNumber(generateApplicationNumber());
        entity.setBorrowerName(request.borrowerName().trim());
        entity.setBorrowerEmail(normalizedEmail);
        entity.setLoanAmount(request.loanAmount());
        entity.setPropertyValue(request.propertyValue());
        entity.setAnnualIncome(request.annualIncome());
        entity.setCreditScore(request.creditScore());
        entity.setPropertyType(request.propertyType());
        entity.setStatus(LoanStatus.SUBMITTED);
        entity.setDecisionNotes("Application submitted and awaiting review");

        return toResponse(repository.save(entity));
    }

    public LoanApplicationResponse updateStatus(Long id, LoanStatusUpdateRequest request) {
        LoanApplication application = getExisting(id);
        List<LoanStatus> allowedStatuses = ALLOWED_TRANSITIONS.getOrDefault(application.getStatus(), List.of());

        if (!allowedStatuses.contains(request.status())) {
            throw new InvalidStateTransitionException(
                    "Cannot move application " + application.getApplicationNumber() +
                            " from " + application.getStatus() + " to " + request.status()
            );
        }

        application.setStatus(request.status());
        application.setDecisionNotes(request.decisionNotes());
        return toResponse(repository.save(application));
    }

    public void delete(Long id) {
        LoanApplication application = getExisting(id);
        if (application.getStatus() == LoanStatus.APPROVED) {
            throw new InvalidStateTransitionException("Approved applications cannot be deleted");
        }
        repository.delete(application);
    }

    private LoanApplication getExisting(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found for id " + id));
    }

    private String generateApplicationNumber() {
        return "SHL-" + Year.now().getValue() + "-" + APPLICATION_SEQUENCE.incrementAndGet();
    }

    private LoanApplicationResponse toResponse(LoanApplication application) {
        return new LoanApplicationResponse(
                application.getId(),
                application.getApplicationNumber(),
                application.getBorrowerName(),
                application.getBorrowerEmail(),
                application.getLoanAmount(),
                application.getPropertyValue(),
                application.getAnnualIncome(),
                application.getCreditScore(),
                application.getPropertyType(),
                application.getStatus(),
                application.getDecisionNotes(),
                application.getCreatedAt(),
                application.getUpdatedAt()
        );
    }
}
