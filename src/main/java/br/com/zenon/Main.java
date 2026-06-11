package br.com.zenon;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class Main {

    static void main() {

        int readQuantity = 10;

        Transaction firstTransaction = new Transaction(
                1L, TransactionType.PAYMENT, new BigDecimal("9839.64"),
                new TransactionCustomer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
                new TransactionCustomer("M1979787155", BigDecimal.ZERO, BigDecimal.ZERO),
                false, false
        );

        Transaction secondTransaction = new Transaction(
                743L, TransactionType.CASH_OUT, new BigDecimal("850002.52"),
                new TransactionCustomer("C1280323807", new BigDecimal("850002.52"), BigDecimal.ZERO),
                new TransactionCustomer("C873221189", new BigDecimal("6510099.11"), new BigDecimal("7360101.63")),
                true, false
        );

        IO.println("Printing example transactions:");
        IO.println(firstTransaction);
        IO.println(secondTransaction);


        TransactionIngestor transactionIngestor = new TransactionIngestor("PS_20174392719_1491204439457_log.csv");
        try {
            IO.println("Printing the first " + readQuantity + " transactions:");
            transactionIngestor.getTheFirstNTransactions(readQuantity).forEach(IO::println);
        } catch (IOException e) {
            IO.println("Error while reading the file: " + e.getMessage());
        }

        TransactionIngestor transactionIngestorBadData = new TransactionIngestor("paysim_with_bad_data.csv");

        try {
            IO.println("------------------------------------------------");
            List<Transaction> transactionList = transactionIngestorBadData.getTheFirstNTransactions(Integer.MAX_VALUE);
            transactionList.forEach(IO::println);
            IO.println(transactionList.size());
        } catch (IOException e) {
            IO.println("Error while reading the file: " + e.getMessage());
        }

        List<Transaction> first50ThousandTransactions;
        try {
            first50ThousandTransactions = transactionIngestor.getTheFirstNTransactions(50_000);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        FraudAnalyzer fraudAnalyzer = new FraudAnalyzer(first50ThousandTransactions);

        List<Transaction> fraudulentTransactions = fraudAnalyzer.fraudulentTransactions();
        IO.println("1. Total de Fraudes: " + fraudulentTransactions.size());

        IO.println("2. Top 3 Fraudes de Maior Valor:");
        fraudAnalyzer.topThreeFraudsAmount()
                .stream()
                .map(BigDecimal::toPlainString)
                .forEach(IO::println);

        IO.println("3. Clientes Suspeitos:");
        fraudAnalyzer.topFiveSuspectsOriginNames()
                .forEach(IO::println);

        IO.println("4. Prejuízo Total: " + fraudAnalyzer.totalLosses());

        IO.println("5. Fraudes por Tipo: ");
        fraudAnalyzer.fraudCountByType()
                .forEach((type, count) -> IO.println(type + ": " + count));


        List<Transaction> first100ThousandTransactions;
        try {
            first100ThousandTransactions = transactionIngestor.getTheFirstNTransactions(100_000);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        IO.println("------------------------------------------------");

        TransactionRepository transactionListRepository = new TransactionListRepository(first100ThousandTransactions);
        String customer = "C1868032458";
        long inicioList = System.nanoTime();
        Optional<Transaction> transactionByOriginNameList = transactionListRepository.findTransactionByOriginName(customer);
        long fimList = System.nanoTime();
        IO.println("Tempo para busca usando List: " + (fimList - inicioList) + "ns");
        transactionByOriginNameList.ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada para o cliente: " + customer));

        Map<String, Transaction> transactionsMap = first100ThousandTransactions
                .stream()
                .collect(Collectors.toMap(t -> t.origin().name(), t -> t));
        TransactionRepository transactionMapRepository = new TransactionMapRepository(transactionsMap);
        long inicioMap = System.nanoTime();
        Optional<Transaction> transactionByOriginNameMap = transactionMapRepository.findTransactionByOriginName(customer);
        long fimMap = System.nanoTime();
        IO.println("Tempo para busca usando Map: " + (fimMap - inicioMap) + "ns");
        transactionByOriginNameMap.ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada para o cliente: " + customer));
    }

}
