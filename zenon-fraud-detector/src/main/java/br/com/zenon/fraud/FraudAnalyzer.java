package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FraudAnalyzer {
    private final List<Transaction> transactions;

    public FraudAnalyzer(List<Transaction> transactions) {
        Objects.requireNonNull(transactions, "transactions must not be null");
        this.transactions = transactions;
    }

    private Stream<Transaction> fraudStream() {
        return transactions.stream()
                .filter(Transaction::isFraud);
    }

    private Stream<Transaction> highestAmountFraudStream() {
        return fraudStream()
                .sorted(Comparator.comparing(Transaction::amount).reversed());
    }

    public Long countFrauds() {
        return fraudStream().count();
    }

    public List<BigDecimal> top3AmountFrauds(int limit) {
        return highestAmountFraudStream()
                .map(Transaction::amount)
                .limit(limit)
                .toList();
    }

    public List<String> topSuspiciousFraudClients(int limit) {
        return highestAmountFraudStream()
                .map(t -> t.origin().name())
                .distinct()
                .limit(limit)
                .toList();
    }

    public BigDecimal totalFraudLoss() {
        return fraudStream()
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<TransactionType, Long> countFraudTransactionsByType() {
        return fraudStream()
                .collect(Collectors.groupingBy(Transaction::type, Collectors.counting()));
    }
}
