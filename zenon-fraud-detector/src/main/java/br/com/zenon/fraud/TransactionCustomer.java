package br.com.zenon.fraud;

import java.math.BigDecimal;

public record TransactionCustomer(String name, BigDecimal oldBalance, BigDecimal newBalance) {
    public TransactionCustomer(String name, BigDecimal oldBalance, BigDecimal newBalance) {
        if (name == null || name.isEmpty()) throw new IllegalArgumentException("name deve ser informado");
        if (oldBalance == null) throw new IllegalArgumentException("oldBalance deve ser informado");
        if (newBalance == null) throw new IllegalArgumentException("newBalance deve ser informado");
        if (oldBalance.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("oldBalance deve ser maior ou igual a 0");
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("newBalance deve ser maior ou igual a 0");
        this.name = name;
        this.oldBalance = oldBalance;
        this.newBalance = newBalance;
    }
}
