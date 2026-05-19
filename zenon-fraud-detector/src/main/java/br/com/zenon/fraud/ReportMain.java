package br.com.zenon.fraud;

public class ReportMain {

    public static void main(String[] args) {
        TransactionReport transactionReport = new TransactionReport("./data/PS_20174392719_1491204439457_log.csv");
        IO.println("Total de linhas: " + transactionReport.getLineCounter());
        IO.println("Total de fraudes: " + transactionReport.getFraudCounter());
        IO.println("Valor total transacionado: " + transactionReport.getTransactionSum());
    }
}
