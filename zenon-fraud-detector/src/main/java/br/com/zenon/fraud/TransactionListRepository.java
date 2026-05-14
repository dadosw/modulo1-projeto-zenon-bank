package br.com.zenon.fraud;

import java.util.List;
import java.util.Optional;

public class TransactionListRepository implements TransactionRepository {
    private final String fileName;

    public TransactionListRepository(String fileName) {
        this.fileName = fileName;
    }

    @Override
    public Optional<List<Transaction>> getTransactionsByOriginName(String originName) {
        TransactionIngestor transactionIngestor = new TransactionIngestor(fileName);
        List<Transaction> transactions = transactionIngestor.getTransactions(100000);
        Optional<List<Transaction>> list = Optional.of(transactions.stream()
                .filter(t -> t.origin().name().equals(originName))
                .toList());
        if(!list.get().isEmpty()){
            list.get().forEach(System.out::println);
        } else {
            IO.println("Transação não encontrada para o cliente " + originName);
        }
        return list;
    }
}
