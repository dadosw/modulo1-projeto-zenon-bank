package br.com.zenon.fraud;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public class TransactionReport {

    private int lineCounter = 0;
    private int fraudCounter = 0;
    private BigDecimal transactionSum = new BigDecimal("0.0");

    public TransactionReport(String fileName) {
        Path path = Path.of(fileName);
        try (Stream<String> lines = Files.lines(path)) {
            lines.forEach(line -> {
                this.lineCounter++;
                if (this.lineCounter > 1) {
                    String[] fields = line.split(",");
                    boolean isFraud = fields[9].equals("1");
                    if (isFraud) {
                        fraudCounter++;
                    }
                    ;
                    BigDecimal amount = new BigDecimal(fields[2]);
                    transactionSum = transactionSum.add(amount);
                }
            });
        } catch (IOException ioException) {
            IO.print("Ocorreu um erro de I/O ao ler o arquivo " + fileName + ioException.getMessage());
        } catch (Exception ex) {
            IO.print("Ocorreu um erro geral ao ler o arquivo " + fileName + ex.getMessage());
        }
    }

    public int getLineCounter() {
        return lineCounter;
    }

    public int getFraudCounter() {
        return fraudCounter;
    }

    public BigDecimal getTransactionSum() {
        return transactionSum;
    }
}

