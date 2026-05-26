package br.com.zenon.fraud;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;
import java.util.ResourceBundle;

public class ReportMain {

    public static void main(String[] args) {
        String language = args.length > 0 ? args[0] : "pt";
        Locale pt = Locale.of(language);
        var integerFormatter = NumberFormat.getIntegerInstance(pt);
        var currencyFormatter = DecimalFormat.getCurrencyInstance(pt);
        currencyFormatter.setCurrency(Currency.getInstance("USD"));

        ResourceBundle report = ResourceBundle.getBundle("report", pt);

        TransactionReport transactionReport = new TransactionReport("./data/PS_20174392719_1491204439457_log.csv");

        String fmtLineCounter = integerFormatter.format(transactionReport.getLineCounter());
        String fmtFraudCounter = integerFormatter.format(transactionReport.getFraudCounter());
        String fmtTransactionSum = currencyFormatter.format(transactionReport.getTransactionSum());

        String msgLineCounter = report.getString("label.total.transactions");
        String msgFraudCounter = report.getString("label.total.frauds");
        String msgTransactionSum = report.getString("label.total.ammount");

        IO.println("""
                %s: %s
                %s: %s
                %s: %s
                """.formatted(
                        msgLineCounter, fmtLineCounter,
                        msgFraudCounter, fmtFraudCounter,
                        msgTransactionSum, fmtTransactionSum
                )
        );
    }
}
