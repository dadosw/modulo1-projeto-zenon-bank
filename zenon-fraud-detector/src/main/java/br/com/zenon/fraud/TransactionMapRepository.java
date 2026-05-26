package br.com.zenon.fraud;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class TransactionMapRepository implements TransactionRepository {
    private final Map<String, Transaction> transactionByOriginName;

    public TransactionMapRepository(List<Transaction> transactions) {
        Objects.requireNonNull(transactions);

        this.transactionByOriginName =
                transactions.stream()
                        .collect(Collectors.toMap(
                                t -> t.origin().name(),
                                Function.identity()
                        ));
    }

    @Override
    public void save(Transaction transaction) {
        this.transactionByOriginName.putIfAbsent(transaction.origin().name(), transaction);
    }

    @Override
    public Optional<Transaction> getTransactionsByOriginName(String originName) {
        return Optional.of(transactionByOriginName.get(originName));
    }
}
