package br.com.zenon;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class FraudAnalyzer {

    private final List<Transaction> transactions;

    public FraudAnalyzer(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    public List<Transaction> fraudulentTransactions() {
        return transactions
                .stream()
                .filter(Transaction::isFraud)
                .toList();
    }

    public List<BigDecimal> topThreeFraudsAmount() {
        return fraudulentTransactions()
                .stream()
                .sorted(Comparator.comparing(Transaction::amount).reversed())
                .map(Transaction::amount)
                .limit(3)
                .toList();
    }

    public List<String> topFiveSuspectsOriginNames() {
        return fraudulentTransactions()
                .stream()
                .sorted(Comparator.comparing(Transaction::amount).reversed())
                .map(transaction -> transaction.origin().name())
                .distinct()
                .limit(5)
                .toList();
    }

    public BigDecimal totalLosses() {
        return fraudulentTransactions()
                .stream()
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<TransactionType, Long> fraudCountByType() {
        return fraudulentTransactions()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                Transaction::transactionType,
                                Collectors.counting()
                        )
                );

    }

}