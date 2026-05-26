package br.com.zenon.fraud;

import java.util.List;

public class DBMain {
    void main(String[] args) {
        ConnectionFactory.getConnection();
        IO.println("Conexão com o DB criada! :)");

        TransactionSQLRepository repository = new TransactionSQLRepository();
//        repository.getTransactionsByOriginName("C1000001")
//                .ifPresentOrElse(IO::println, () -> System.out.println("Nenhuma transacao encontrada para C1000001!"));
//        repository.getTransactionsByOriginName("C123456")
//                .ifPresentOrElse(IO::println, () -> {IO.println("Nenhuma transacao encontrada para C123456!");});

        TransactionIngestor ingestor = new TransactionIngestor();

        long startTimeSQL = System.nanoTime();
        List<Transaction> transactions = ingestor.getTransactions(10000, "./data/PS_20174392719_1491204439457_log.csv");
        IO.println(transactions.size());

        IO.println("Iniciando adição das transações no BD...");
        transactions.forEach(repository::save);

        long endTimeSQL = System.nanoTime();
        IO.println("Tempo de busca - Map (ms): " + (endTimeSQL - startTimeSQL) / 1_000_000.0);

        repository.getTransactionsByOriginName("C123456")
               .ifPresentOrElse(IO::println, () -> {IO.println("Nenhuma transacao encontrada para C123456!");});
    }

}
