package br.com.zenon;

import java.util.Map;
import java.util.Optional;

public class TransactionMapRepository implements TransactionRepository {

    private final Map<String, Transaction> transactions;

    public TransactionMapRepository(Map<String, Transaction> transactions) {
        this.transactions = transactions;
    }

    public Optional<Transaction> findTransactionByOriginName(String originName) {
        return Optional.ofNullable(transactions.get(originName));
    }

    @Override
    public Transaction save(Transaction transaction) {
        transactions.put(transaction.origin().name(), transaction);
        return transaction;
    }

}
