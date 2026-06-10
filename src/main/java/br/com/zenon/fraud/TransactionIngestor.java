package br.com.zenon.fraud;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public class TransactionIngestor {

    private List<Transaction> transactions;
    private String fileName;

    public TransactionIngestor(String fileName) {
        this.fileName = fileName;
    }

    public List<Transaction> getTheFirstNTransactions(int n) throws IOException {
        Path path = Path.of("data/" + fileName);
        try (BufferedReader bufferedReader = Files.newBufferedReader(path)) {
            return bufferedReader.lines()
                    .skip(1)
                    .map(this::toTransaction)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .limit(n)
                    .toList();
        }
    }

    private Optional<Transaction> toTransaction(String fileLine) {
        String[] fields = fileLine.split(",");
        try {
            return Optional.of(new Transaction(
                    Long.parseLong(fields[0]),
                    TransactionType.valueOf(fields[1]),
                    new BigDecimal(fields[2]),
                    new TransactionCustomer(fields[3], new BigDecimal(fields[4]), new BigDecimal(fields[5])),
                    new TransactionCustomer(fields[6], new BigDecimal(fields[7]), new BigDecimal(fields[8])),
                    "1".equals(fields[9]),
                    "1".equals(fields[10])
            ));
        } catch (Exception e) {
            System.err.println("Erro: " + fileLine + " | " + e);
        }
        return Optional.empty();
    }
}
