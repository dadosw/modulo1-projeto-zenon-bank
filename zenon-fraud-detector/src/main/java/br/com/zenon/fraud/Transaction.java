package  br.com.zenon.fraud;

import java.math.BigDecimal;
import java.util.Objects;

public record Transaction(int step, TransactionType type, BigDecimal amount, TransactionCustomer origin,
                          TransactionCustomer recipient, boolean isFraud, boolean isFlaggedFraud) {

    public Transaction {

        Objects.requireNonNull(origin);
        Objects.requireNonNull(recipient);
        Objects.requireNonNull(type);
        Objects.requireNonNull(amount);
        if (step < 1) throw new IllegalArgumentException("step deve ser maior ou igual a 1");
        if (amount.signum() < 0) throw new IllegalArgumentException("amount deve ser maior ou igual a 0");
    }
}
