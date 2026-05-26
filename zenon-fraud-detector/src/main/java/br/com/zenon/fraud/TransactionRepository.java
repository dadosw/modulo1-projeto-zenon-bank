package br.com.zenon.fraud;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository {
    void save(Transaction transaction);
    public Optional<Transaction> getTransactionsByOriginName(String originName);
}
