package br.com.zenon.fraud;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

public class TransactionIngestor {
    private final String fileName;

    public TransactionIngestor(String fileName) {
        this.fileName = fileName;
    }

    public List<Transaction> getTransactions(int maxLines) throws IOException {
        List<Transaction> transactions = new ArrayList<>();

        Path path = Paths.get(fileName);
        File file = path.toFile();
        if (file.exists()) {
            BufferedReader br = new BufferedReader(new FileReader(file));
            int count = 0;
            String line;
            while ((line = br.readLine()) != null) {
                if (count == 0) {
                    count++;
                    continue;
                }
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
                    transactions.add(transaction);
                } catch (Exception e) {
                    IO.println("ERRO: " + line + e.getMessage());
                }
                count += 1;
                if (count > maxLines) {
                    break;
                }
            }
        }

        return transactions;
    }
}
