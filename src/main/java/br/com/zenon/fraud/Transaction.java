package br.com.zenon.fraud;

import java.math.BigDecimal;

public record Transaction(
        long step, TransactionType  transactionType, BigDecimal amount,
        TransactionCustomer origin, TransactionCustomer recipient,
        boolean isFraud, boolean isFlaggedFraud
) {
    public Transaction {
        if (step < 1) {
            throw new IllegalArgumentException("Step should be greater than 0: " + step);
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount should not be null or negative:  " + amount);
        }
    }
}
