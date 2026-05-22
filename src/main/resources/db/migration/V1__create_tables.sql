-- =============================================
-- V1: Create all tables for Bank System
-- =============================================

CREATE TABLE IF NOT EXISTS users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        ENUM('ADMIN','EMPLOYEE','CLIENT') NOT NULL,
    enabled     BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_users_email (email)
);

CREATE TABLE IF NOT EXISTS clients (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    client_type         ENUM('INDIVIDUAL','COMPANY') NOT NULL,
    -- INDIVIDUAL fields
    first_name          VARCHAR(100),
    last_name           VARCHAR(100),
    egn                 VARCHAR(10) UNIQUE,
    -- COMPANY fields
    company_name        VARCHAR(255),
    eik                 VARCHAR(13) UNIQUE,
    representative_name VARCHAR(255),
    INDEX idx_clients_egn (egn),
    INDEX idx_clients_eik (eik)
);

CREATE TABLE IF NOT EXISTS client_profiles (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    client_id   BIGINT NOT NULL UNIQUE,
    user_id     BIGINT NOT NULL UNIQUE,
    email       VARCHAR(255) NOT NULL,
    phone       VARCHAR(20),
    address     VARCHAR(500),
    status      ENUM('ACTIVE','INACTIVE','BLOCKED') NOT NULL DEFAULT 'ACTIVE',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_profile_client FOREIGN KEY (client_id) REFERENCES clients(id),
    CONSTRAINT fk_profile_user   FOREIGN KEY (user_id)   REFERENCES users(id),
    INDEX idx_profile_user_id (user_id),
    INDEX idx_profile_client_id (client_id)
);

CREATE TABLE IF NOT EXISTS bank_accounts (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    iban        VARCHAR(34) NOT NULL UNIQUE,
    balance     DECIMAL(19,4) NOT NULL DEFAULT 0.0000,
    status      ENUM('ACTIVE','CLOSED') NOT NULL DEFAULT 'ACTIVE',
    client_id   BIGINT NOT NULL,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_account_client FOREIGN KEY (client_id) REFERENCES clients(id),
    INDEX idx_account_iban (iban),
    INDEX idx_account_client (client_id)
);

CREATE TABLE IF NOT EXISTS loan_products (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    type            ENUM('CONSUMER','MORTGAGE') NOT NULL,
    interest_rate   DECIMAL(5,2) NOT NULL,
    max_amount      DECIMAL(19,4) NOT NULL,
    max_term_months INT NOT NULL
);

CREATE TABLE IF NOT EXISTS loans (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    client_id             BIGINT NOT NULL,
    loan_product_id       BIGINT NOT NULL,
    amount                DECIMAL(19,4) NOT NULL,
    term_months           INT NOT NULL,
    annual_interest_rate  DECIMAL(5,2) NOT NULL,
    status                ENUM('ACTIVE','PAID_OFF','OVERDUE') NOT NULL DEFAULT 'ACTIVE',
    created_at            DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_loan_client  FOREIGN KEY (client_id)       REFERENCES clients(id),
    CONSTRAINT fk_loan_product FOREIGN KEY (loan_product_id) REFERENCES loan_products(id),
    INDEX idx_loan_client (client_id)
);

CREATE TABLE IF NOT EXISTS repayment_installments (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    loan_id             BIGINT NOT NULL,
    installment_number  INT NOT NULL,
    due_date            DATE NOT NULL,
    total_payment       DECIMAL(19,4) NOT NULL,
    principal_part      DECIMAL(19,4) NOT NULL,
    interest_part       DECIMAL(19,4) NOT NULL,
    remaining_principal DECIMAL(19,4) NOT NULL,
    status              ENUM('PENDING','PAID') NOT NULL DEFAULT 'PENDING',
    paid_at             DATETIME,
    CONSTRAINT fk_installment_loan FOREIGN KEY (loan_id) REFERENCES loans(id),
    INDEX idx_installment_loan (loan_id)
);
