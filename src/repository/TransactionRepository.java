package repository;

import domain.Account;
import domain.Transaction;

import java.util.*;
import java.util.stream.Collectors;

public class TransactionRepository {
    private final Map<String, List<Transaction>> txByAccount = new HashMap<>();

    public void add(Transaction transaction) {
        txByAccount.computeIfAbsent(transaction.getAccountNumber(),
                (k) -> new ArrayList<>()
                ).add(transaction);
    }

    public List<Transaction> findByAccount(Account account){
        return txByAccount.getOrDefault(account.getAccountNumber(), Collections.emptyList()).stream().sorted(Comparator.comparing(Transaction::getTimestamp)).collect(Collectors.toList());
    }
}
