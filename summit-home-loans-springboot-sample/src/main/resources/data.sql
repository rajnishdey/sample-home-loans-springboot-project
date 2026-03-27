INSERT INTO loan_applications (
    application_number,
    borrower_name,
    borrower_email,
    loan_amount,
    property_value,
    annual_income,
    credit_score,
    property_type,
    status,
    decision_notes,
    created_at,
    updated_at
) VALUES
('SHL-2026-1001', 'Alicia Carter', 'alicia.carter@summithomeloans.demo', 325000.00, 430000.00, 145000.00, 741, 'PRIMARY_RESIDENCE', 'UNDER_REVIEW', 'Income verification pending', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('SHL-2026-1002', 'Marcus Bennett', 'marcus.bennett@summithomeloans.demo', 210000.00, 275000.00, 112000.00, 712, 'SECOND_HOME', 'SUBMITTED', 'Application submitted and awaiting review', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON DUPLICATE KEY UPDATE
    borrower_name = VALUES(borrower_name),
    loan_amount = VALUES(loan_amount),
    property_value = VALUES(property_value),
    annual_income = VALUES(annual_income),
    credit_score = VALUES(credit_score),
    property_type = VALUES(property_type),
    status = VALUES(status),
    decision_notes = VALUES(decision_notes),
    updated_at = CURRENT_TIMESTAMP;
