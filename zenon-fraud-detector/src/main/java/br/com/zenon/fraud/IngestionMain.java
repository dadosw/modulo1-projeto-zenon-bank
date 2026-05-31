package br.com.zenon.fraud;

import java.util.List;

public class IngestionMain {
    void main(String[] args) {

        var repository = new TransactionSQLRepository();

        var ingestor = new EfficientTransactionIngestor();

        long startTimeSQL = System.nanoTime();
        ingestor.readAsBatch("./data/PS_20174392719_1491204439457_log.csv", repository::saveAll);

        long endTimeSQL = System.nanoTime();
        IO.println("Tempo de ingestão no BD - Map (ms): " + (endTimeSQL - startTimeSQL) / 1_000_000.0);
    }
}
