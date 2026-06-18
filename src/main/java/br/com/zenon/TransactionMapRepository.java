package br.com.zenon;

import java.util.List;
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
    public void save(Transaction transaction) {
        transactions.put(transaction.origin().name(), transaction);
    }

    @Override
    public void batchSave(List<Transaction> transactionsToBeSaved) {
        transactionsToBeSaved.forEach(transaction -> transactions.put(transaction.origin().name(), transaction));
    }

}
