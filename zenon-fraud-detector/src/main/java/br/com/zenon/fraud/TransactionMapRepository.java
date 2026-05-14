package br.com.zenon.fraud;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class TransactionMapRepository implements TransactionRepository {
    private final String fileName;
    public TransactionMapRepository(String fileName) {
        this.fileName = fileName;
    }

    @Override
    public Optional<List<Transaction>> getTransactionsByOriginName(String originName) {
        TransactionIngestor transactionIngestor = new TransactionIngestor(fileName);
        Map<String, Transaction> transactions = transactionIngestor.getTransactionsMap(100000);
        Transaction transaction = transactions.get(originName);
        IO.println(Objects.requireNonNullElseGet(transaction, () -> "Transação não encontrada para o cliente " + originName));
        List<Transaction> list = new ArrayList<>();
        list.add(transaction);
        return Optional.of(list);
    }
}
