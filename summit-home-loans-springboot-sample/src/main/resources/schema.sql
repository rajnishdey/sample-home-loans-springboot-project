CREATE TABLE IF NOT EXISTS loan_applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_number VARCHAR(30) NOT NULL UNIQUE,
    borrower_name VARCHAR(120) NOT NULL,
    borrower_email VARCHAR(120) NOT NULL UNIQUE,
    loan_amount DECIMAL(15, 2) NOT NULL,
    property_value DECIMAL(15, 2) NOT NULL,
    annual_income DECIMAL(15, 2) NOT NULL,
    credit_score INT NOT NULL,
    property_type VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    decision_notes VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
