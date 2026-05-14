package br.com.zenon.fraud;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class TransactionIngestor {
    private final String fileName;

    public TransactionIngestor(String fileName) {
        this.fileName = fileName;
    }

    public List<Transaction> getTransactions(int maxLines) {
        Path path = Paths.get(fileName);
        try {
            List<String> lines = Files.readAllLines(path);
            return lines.stream()
                    .skip(1)
                    .limit(maxLines)
                    .map(this::parseTransaction)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .toList();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o arquivo: " + fileName);
        }
    }

    public Map<String, Transaction> getTransactionsMap(int maxLines) {
        Path path = Paths.get(fileName);
        try {
            List<String> lines = Files.readAllLines(path);
            return lines.stream()
                    .skip(1)
                    .limit(maxLines)
                    .map(this::parseTransaction)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(
                            Collectors.toMap(
                                    t -> t.origin().name(),
                                    Function.identity()
                            )
                    );
        } catch (Exception e) {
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
