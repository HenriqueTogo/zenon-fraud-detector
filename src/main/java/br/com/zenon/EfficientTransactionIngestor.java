package br.com.zenon;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class EfficientTransactionIngestor {

    public static final int BATCH_SIZE = 5_000;
    private final Semaphore dbSemaphore = new Semaphore(100);

    public void readAsStream(String fileName, Consumer<Transaction> transactionConsumer, int n) throws IOException {
        Path path = Path.of("data/" + fileName);
        try (Stream<String> lines = Files.lines(path)) {
            lines
                    .skip(1)
                    .map(TransactionIngestor::toTransaction)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .limit(n)
                    .forEach(transactionConsumer);
        }
    }

    public void readBatch(String fileName, Consumer<List<Transaction>> transactionConsumer, int n) throws IOException {
        Path path = Path.of("data/" + fileName);
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
                Stream<String> lines = Files.lines(path).skip(1).limit(n)) {

            Iterator<String> iterator = lines.iterator();
            ArrayList<String> batchLines = new ArrayList<>();
            while (iterator.hasNext()) {
                String line = iterator.next();
                batchLines.add(line);
                if (batchLines.size() == BATCH_SIZE) {
                    IO.println("Processando batch de " + BATCH_SIZE + " transações...");
                    List<String> currentBatchCopy = List.copyOf(batchLines);
                    executor.submit(() -> {
                        try {
                            executeBatch(currentBatchCopy, transactionConsumer);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                    batchLines.clear();
                }
            }
            if (!batchLines.isEmpty()) {
                IO.println("Processando batch final de " + batchLines.size() + " transações...");
                List<String> currentBatchCopy = List.copyOf(batchLines);
                executor.submit(() -> {
                    try {
                        executeBatch(currentBatchCopy, transactionConsumer);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }
        }
    }

    private void executeBatch(List<String> batchLines, Consumer<List<Transaction>> transactionConsumer) {
        List<Transaction> batch = batchLines.stream()
                .map(TransactionIngestor::toTransaction)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();

        try {
            dbSemaphore.acquire();
            try {
                transactionConsumer.accept(batch);
            } finally {
                dbSemaphore.release();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

    }

}
