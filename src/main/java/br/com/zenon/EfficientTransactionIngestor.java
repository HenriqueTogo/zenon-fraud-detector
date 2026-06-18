package br.com.zenon;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class EfficientTransactionIngestor {

    public static final int BATCH_SIZE = 5_000;

    public EfficientTransactionIngestor() {
    }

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
        try (Stream<String> lines = Files.lines(path).skip(1).limit(n)) {

            Iterator<String> iterator = lines.iterator();
            ArrayList<String> batchLines = new ArrayList<>();
            while (iterator.hasNext()) {
                String line = iterator.next();
                batchLines.add(line);
                if (batchLines.size() == BATCH_SIZE) {
                    executeBatch(batchLines, transactionConsumer);
                    batchLines.clear();
                }
            }
            if (!batchLines.isEmpty()) {
                executeBatch(batchLines, transactionConsumer);
            }
        }
    }

    private void executeBatch(List<String> batchLines, Consumer<List<Transaction>> transactionConsumer) {
        List<Transaction> batch = batchLines.stream()
                .map(TransactionIngestor::toTransaction)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
        transactionConsumer.accept(batch);
    }

}
