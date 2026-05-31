package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class EfficientTransactionIngestor {

    public static final int FRAUD_LIMIT = 10_000;
    public static final int LINE_BATCH_SIZE = 2_500;

    private final Semaphore dbPermits = new Semaphore(10);

    public void readAsBatch(String fileName, Consumer<List<Transaction>> batchConsumer) {

        Path path = Paths.get(fileName);
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
             Stream<String> lines = Files.lines(path).skip(1)) {
            var iterator =   lines.iterator();

            List<String> lineBatch = new ArrayList<>(LINE_BATCH_SIZE);

            while (iterator.hasNext()) {
                String line = iterator.next();
                lineBatch.add(line);

                if (lineBatch.size() >= LINE_BATCH_SIZE) {
                    IO.println("Executando batch ingestor...");
                    final List<String> currentLineBatch = List.copyOf(lineBatch);
                    executor.submit(() -> {
                        try {
                            executeBatch(currentLineBatch, batchConsumer);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                    lineBatch.clear();
                }
            }

            if (!lineBatch.isEmpty()) {
                IO.println("Executando batch final ingestor...");
                final List<String> currentLineBatch = List.copyOf(lineBatch);
                executor.submit(() -> {
                    try {
                        executeBatch(currentLineBatch, batchConsumer);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }

        } catch (Exception e) {
            IO.println(e.getMessage());
            throw new RuntimeException("Erro ao ler o arquivo: " + fileName);
        }
    }

    public void executeBatch(List<String> lineBatch, Consumer<List<Transaction>> batchConsumer) {
        List<Transaction> transactionBatch = lineBatch
                .stream()
                .map(this::parseTransaction)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
        try {
            dbPermits.acquire();
            try {
                batchConsumer.accept(transactionBatch);
            } finally {
                dbPermits.release();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void readAsStream(int maxLines, String fileName, Consumer<Transaction> consumer) {
        Path path = Path.of(fileName);
        try (Stream<String> lines = Files.lines(path);){
             lines
                .skip(1)
                .limit(maxLines)
                .map(this::parseTransaction)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .forEach(consumer);
        } catch (Exception e) {
            IO.println(e.getMessage());
            throw new RuntimeException("Erro ao ler o arquivo: " + fileName);
        }
    }

    private Optional<Transaction> parseTransaction(String line) {
        String[] lineChunks = line.split(",");
        try {
            Transaction transaction = new Transaction(
                    Integer.parseInt(lineChunks[0]),
                    TransactionType.valueOf(lineChunks[1]),
                    new BigDecimal(lineChunks[2]),
                    new TransactionCustomer(
                            lineChunks[3],
                            new BigDecimal(lineChunks[4]),
                            new BigDecimal(lineChunks[5])
                    ),
                    new TransactionCustomer(
                            lineChunks[6],
                            new BigDecimal(lineChunks[7]),
                            new BigDecimal(lineChunks[8])
                    ),
                    lineChunks[9].equals("1"),
                    lineChunks[10].equals("1")
            );
            return Optional.of(transaction);
        } catch (Exception e) {
            System.err.println("Erro ao fazer o parse da linha: " + line + " => " + e.getMessage());
            return Optional.empty();
        }
    }
}
