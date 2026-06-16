CREATE TABLE IF NOT EXISTS TRANSACTIONS (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    step BIGINT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(19,4) NOT NULL,

    origin_name VARCHAR(100) NOT NULL,
    origin_old_balance DECIMAL(19,4) NOT NULL,
    origin_new_balance DECIMAL(19,4) NOT NULL,

    recipient_name VARCHAR(100) NOT NULL,
    recipient_old_balance DECIMAL(19,4) NOT NULL,
    recipient_new_balance DECIMAL(19,4) NOT NULL,

    is_fraud BOOLEAN NOT NULL,
    is_flagged_fraud BOOLEAN NOT NULL,

    INDEX idx_step (step),
    INDEX idx_transaction_type (transaction_type),
    INDEX idx_origin_name (origin_name),
    INDEX idx_recipient_name (recipient_name),
    INDEX idx_is_fraud (is_fraud)
);