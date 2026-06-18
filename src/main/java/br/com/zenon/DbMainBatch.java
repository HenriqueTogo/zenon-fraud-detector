package br.com.zenon;

import java.io.IOException;

public class DbMainBatch {
    void main() {
        int total = 10_000;

        TransactionSQLRepository transactionSQLRepository = new TransactionSQLRepository(DriverManagerFactory.getConnection());
        EfficientTransactionIngestor transactionIngestor = new EfficientTransactionIngestor();

        try {
            long inicio = System.nanoTime();
//            transactionIngestor.readAsStream("PS_20174392719_1491204439457_log.csv", transactionSQLRepository::save, total);
            transactionIngestor.readBatch("PS_20174392719_1491204439457_log.csv", transactionSQLRepository::batchSave, total);
            long fim = System.nanoTime();
            IO.println("Tempo total do INSERT de " + total + " transações: " + (fim - inicio)/1_000_000_000.0 + " s");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}
