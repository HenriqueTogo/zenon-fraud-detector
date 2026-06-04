package br.com.zenon.fraud;

import java.math.BigDecimal;

public record Transaction(
        long step, TransactionType  transactionType, BigDecimal amount,
        TransactionCustomer origin, TransactionCustomer recipient,
        boolean isFraud, boolean isFlaggedFraud
) {}
