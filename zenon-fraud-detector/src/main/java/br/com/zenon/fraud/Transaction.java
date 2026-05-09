package  br.com.zenon.fraud;

import java.math.BigDecimal;

public record Transaction(int step, TransactionType type, BigDecimal amount, TransactionCustomer origin,
                          TransactionCustomer recipient, boolean isFraud, boolean isFlaggedFraud) {

    public Transaction(int step, TransactionType type, BigDecimal amount, TransactionCustomer origin,
                       TransactionCustomer recipient, boolean isFraud, boolean isFlaggedFraud) {
        if (step < 1) throw new IllegalArgumentException("step deve ser maior ou igual a 1");
        if (type == null || amount == null || origin == null || recipient == null) {
            throw new IllegalArgumentException("os parâmetros não podem ser nulos");
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("amount deve ser maior ou igual a 0");
        this.step = step;
        this.type = type;
        this.amount = amount;
        this.origin = origin;
        this.recipient = recipient;
        this.isFraud = isFraud;
        this.isFlaggedFraud = isFlaggedFraud;
    }
}
