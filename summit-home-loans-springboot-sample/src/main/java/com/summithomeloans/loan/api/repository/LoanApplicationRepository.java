package com.summithomeloans.loan.api.repository;

import com.summithomeloans.loan.api.entity.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {
    Optional<LoanApplication> findByApplicationNumber(String applicationNumber);

    boolean existsByBorrowerEmailIgnoreCase(String borrowerEmail);
}
