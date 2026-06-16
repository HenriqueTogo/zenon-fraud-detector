package br.com.zenon;

import java.io.IOException;
import java.sql.*;
import java.util.List;

public class DbMain {
    static void main() {
        TransactionIngestor transactionIngestor = new TransactionIngestor("PS_20174392719_1491204439457_log.csv");
        TransactionSQLRepository transactionSQLRepository = new TransactionSQLRepository(DriverManagerFactory.getConnection());
        List<Transaction> theFirstNTransactions;

        try {
            theFirstNTransactions = transactionIngestor.getTheFirstNTransactions(10_000);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        long inicio = System.nanoTime();
        theFirstNTransactions.forEach(transactionSQLRepository::save);
        long fim = System.nanoTime();
        IO.println("Tempo total do INSERT de 10.000 transações: " + (fim - inicio)/1000_000_000.0 + " s");

        transactionSQLRepository.findTransactionByOriginName("C1231006815").ifPresentOrElse(
                transaction -> IO.println("Transação encontrada: " + transaction),
                () -> IO.println("Transação não encontrada")
        );

        transactionSQLRepository.findTransactionByOriginName("C12345").ifPresentOrElse(
                transaction -> IO.println("Transação encontrada: " + transaction),
                () -> IO.println("Transação não encontrada")
        );


    }
}
