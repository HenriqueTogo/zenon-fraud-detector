package br.com.zenon;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Stream;

public class TransactionReport {

    private long totalLinhas = 0;
    private long totalFraudes = 0;
    private BigDecimal totalTransacionado = BigDecimal.ZERO;

    public TransactionReport() throws IOException {

        String FILE_NAME = "data/PS_20174392719_1491204439457_log.csv";
        TransactionIngestor transactionIngestor = new TransactionIngestor(FILE_NAME);
        Path path = Path.of(FILE_NAME);

        try (Stream<String> stream = Files.lines(path)) {
            stream.skip(1)
                .forEach(line -> {
                    this.totalLinhas++;
                    Optional<Transaction> transactionOptional = transactionIngestor.toTransaction(line);
                    if (transactionOptional.isPresent()) {
                        Transaction transaction = transactionOptional.get();
                        this.totalTransacionado = this.totalTransacionado.add(transaction.amount());
                        if (transaction.isFraud()) {
                            this.totalFraudes++;
                        }
                    }
                });
        }
    }

    public long getTotalLinhas() {
        return totalLinhas;
    }

    public long getTotalFraudes() {
        return totalFraudes;
    }

    public BigDecimal getTotalTransacionado() {
        return totalTransacionado;
    }
}
