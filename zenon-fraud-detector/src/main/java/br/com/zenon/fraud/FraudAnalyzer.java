package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class FraudAnalyzer {
    private final List<Transaction> transactions;

    public FraudAnalyzer(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    public void analyze() {
        List<Transaction> frauds = transactions.stream().filter(Transaction::isFraud).toList();
        IO.println("1. Total de Fraudes: " + frauds.size());

        List<Transaction> top3 = transactions.stream().sorted(Comparator.comparing(Transaction::amount).reversed()).limit(3).toList();
        IO.println("2. Top 3 Fraudes de Maior Valor:");

        NumberFormat moedaBR = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
        top3.stream()
                .map(Transaction::amount)
                .map(moedaBR::format)
                .forEach(System.out::println);

        IO.println("3. Clientes Suspeitos:");
        List<Transaction> top5 = transactions.stream().sorted(Comparator.comparing(Transaction::amount).reversed()).limit(5).toList();
        top5.stream().map(t -> t.origin().name()).distinct().forEach(System.out::println);

        BigDecimal prejuizo = transactions.stream()
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        IO.println("4. Prejuízo Total: " + moedaBR.format(prejuizo));

        Map<TransactionType, Long> countTransactionByType = transactions.stream()
                .collect(
                        Collectors.groupingBy(
                                Transaction::type,
                                Collectors.counting()
                        )
                );
        IO.println("5. Fraudes Por Tipo:");
        NumberFormat intBR = NumberFormat.getNumberInstance(Locale.of("pt", "BR"));
        countTransactionByType.forEach((type, count) -> {
            IO.println(" - " + type.name() + ": " + intBR.format(count));
        });
    }
}
