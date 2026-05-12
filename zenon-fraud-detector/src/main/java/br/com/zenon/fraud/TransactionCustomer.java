package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.util.Objects;

public record TransactionCustomer(String name, BigDecimal oldBalance, BigDecimal newBalance) {
    public TransactionCustomer {
        Objects.requireNonNull(name);
        Objects.requireNonNull(oldBalance);
        Objects.requireNonNull(newBalance);
        if (name.trim().isEmpty()) throw new IllegalArgumentException("name não pode ser vazio");
        if (oldBalance.signum() < 0) throw new IllegalArgumentException("oldBalance deve ser maior ou igual a 0");
        if (newBalance.signum() < 0) throw new IllegalArgumentException("newBalance deve ser maior ou igual a 0");
    }
}
