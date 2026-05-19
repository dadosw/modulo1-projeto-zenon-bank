package br.com.zenon.fraud;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Main {
    void main() throws IOException {
        Transaction transaction1 = new Transaction(1, TransactionType.PAYMENT, new BigDecimal("9839.64"),
                new TransactionCustomer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
                new TransactionCustomer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0")),
                false, false);
        Transaction transaction2 = new Transaction(743, TransactionType.CASH_OUT, new BigDecimal("850002.52"),
                new TransactionCustomer("C1280323807", new BigDecimal("850002.52"), new BigDecimal("0.0")),
                new TransactionCustomer("C873221189", new BigDecimal("6510099.11"), new BigDecimal("7360101.63")),
                true, false);

        IO.println(transaction1);
        IO.println(transaction2);

        TransactionIngestor ti = new TransactionIngestor();
        List<Transaction> transactions = ti.getTransactions(1000, "./data/PS_20174392719_1491204439457_log.csv");
        IO.println((long) transactions.size());
        for(int i = 0; i < 10; i++) {
            IO.println(transactions.get(i));
        }

        IO.println("-------------------------------------------------------------------------------------------------");

        Path path = Path.of("./data/paysim_with_bad_data.csv");

        int size = (int) Files.readAllLines(path).size();
        IO.println("Tamanho do arquivo: " + (long) size);
        TransactionIngestor ti2 = new TransactionIngestor();
        List<Transaction> transactions2 = ti2.getTransactions(size, "./data/paysim_with_bad_data.csv");
        IO.println("Identificadas " + (long) transactions2.size() + " transações");
        transactions2.forEach(System.out::println);

        IO.println("-------------------------------------------------------------------------------------------------");

        List<Transaction> t3 = ti.getTransactions(50000, "data/PS_20174392719_1491204439457_log.csv");
        FraudAnalyzer analyzer = new FraudAnalyzer(t3);
        IO.println("1. Total de Fraudes: " + analyzer.countFrauds());
        IO.println("2. Top 3 Fraudes de Maior Valor:");
        List<BigDecimal> top3frauds = analyzer.top3AmountFrauds(3);
        top3frauds.forEach(a -> IO.println("- %.2f".formatted(a)));
        IO.println("3. Clientes Suspeitos:");
        analyzer.topSuspiciousFraudClients(5).forEach(System.out::println);
        IO.println("4. Prejuízo Total: %.2f".formatted(analyzer.totalFraudLoss()));
        IO.println("5. Fraudes por Tipo:");
        Map<TransactionType, Long> transactionTypeLongMap = analyzer.countFraudTransactionsByType();
        transactionTypeLongMap.forEach((type, count) -> {IO.println(" - " + type.name() + ": " + count);});



        IO.println("-------------------------------------------------------------------------------------------------");
        TransactionIngestor transactionIngestor = new TransactionIngestor();
        List<Transaction> transactions1 = transactionIngestor.getTransactions(100000, "./data/PS_20174392719_1491204439457_log.csv");

        TransactionRepository tlr = new TransactionListRepository(transactions1);

        String existingOriginName = "C1231006815";
        tlr.getTransactionsByOriginName(existingOriginName)
                .ifPresentOrElse(System.out::println, () -> IO.println("Nenhuma transaction encontrada para " + existingOriginName));

        String notFoundOriginName = "C12345";
        tlr.getTransactionsByOriginName(notFoundOriginName)
                .ifPresentOrElse(System.out::println, () -> IO.println("Nenhuma transação encontrada para " + notFoundOriginName));

        String lastOriginName = "C1868032458";

        long startTimeList = System.nanoTime();
        tlr.getTransactionsByOriginName(lastOriginName)
                .ifPresentOrElse(IO::println, () -> IO.println("Transacao nao encontrada para " + lastOriginName));
        long endTimeList = System.nanoTime();
        IO.println("Tempo de busca - List (ms): " + (endTimeList - startTimeList) / 1_000_000.0);

        TransactionRepository transactionRepository = new TransactionMapRepository(transactions1);
        startTimeList = System.nanoTime();
        transactionRepository.getTransactionsByOriginName(lastOriginName)
                .ifPresentOrElse(IO::println, () -> IO.println("Transacao nao encontrada para " + lastOriginName));
        endTimeList = System.nanoTime();
        IO.println("Tempo de busca - Map (ms): " + (endTimeList - startTimeList) / 1_000_000.0);


        IO.println("-------------------------------------------------------------------------------------------------");

        TransactionIngestor ingestor = new TransactionIngestor();
        var lista = ingestor.getTransactions(10000000, "./data/PS_20174392719_1491204439457_log.csv");
    }


}
