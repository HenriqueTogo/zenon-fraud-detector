package br.com.zenon.fraud;

import java.math.BigDecimal;

public record TransactionCustomer(
        String name, BigDecimal oldBalance, BigDecimal newBalance
) {
    public TransactionCustomer {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name should not be null or blank: " + name);
        }
        if (oldBalance == null || oldBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Old balance should not be null or negative: " + oldBalance);
        }
        if (newBalance == null || newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("New balance should not be null or negative: " + newBalance);
        }
    }
}
