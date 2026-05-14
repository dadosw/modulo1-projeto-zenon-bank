package br.com.zenon.fraud;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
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

        TransactionIngestor ti = new TransactionIngestor("./data/PS_20174392719_1491204439457_log.csv");
        List<Transaction> transactions = ti.getTransactions(1000);
        IO.println((long) transactions.size());
        for(int i = 0; i < 10; i++) {
            IO.println(transactions.get(i));
        }

        IO.println("-------------------------------------------------------------------------------------------------");

        Path path = Path.of("./data/paysim_with_bad_data.csv");

        int size = (int) Files.readAllLines(path).size();
        IO.println("Tamanho do arquivo: " + (long) size);
        TransactionIngestor ti2 = new TransactionIngestor("./data/paysim_with_bad_data.csv");
        List<Transaction> transactions2 = ti2.getTransactions(size);
        IO.println("Identificadas " + (long) transactions2.size() + " transações");
        transactions2.forEach(System.out::println);

        IO.println("-------------------------------------------------------------------------------------------------");

        List<Transaction> t3 = ti.getTransactions(50000);
        FraudAnalyzer analyzer = new FraudAnalyzer(t3);
        analyzer.analyze();

        IO.println("-------------------------------------------------------------------------------------------------");

        TransactionRepository tlr = new TransactionListRepository("./data/PS_20174392719_1491204439457_log.csv");
        Optional<List<Transaction>> c1231006815 = tlr.getTransactionsByOriginName("C1231006815");
        Optional<List<Transaction>> C12345 = tlr.getTransactionsByOriginName("C12345");

        // C1868032458
        IO.println("Com lista >>>>>>>>>>>>>>>>>>>>>>");
        long inicio = System.nanoTime();
        tlr.getTransactionsByOriginName("C1868032458");
        long fin = System.nanoTime();
        IO.println("List: tempo decorrido: " + (fin - inicio) + " nanos");
        IO.println("Com Map >>>>>>>>>>>>>>>>>>>>>>>");
        TransactionRepository tmr = new TransactionMapRepository("./data/PS_20174392719_1491204439457_log.csv");
        inicio = System.nanoTime();
        tmr.getTransactionsByOriginName("C1868032458");
        fin = System.nanoTime();
        IO.println("Map: tempo decorrido: " + (fin - inicio) + " nanos");
    }


}
