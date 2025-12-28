package service.impl;

import domain.Account;
import domain.Transaction;
import repository.AccountRepository;
import repository.TransactionRepository;
import service.BankService;
import util.AccountType;
import util.TransactionType;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class BankServiceImpl implements BankService {
    private final AccountRepository accountRepository = new AccountRepository();
    private final TransactionRepository transactionRepository = new TransactionRepository();
    @Override
    public String openAccount(String name, String email, String accountType) {
        String customerId = UUID.randomUUID().toString();
        String accountNumber = getAccountNumber();
        Account account = new Account
                .AccountBuilder()
                .accountNumber(accountNumber)
                .customerId(customerId)
                .accountType(AccountType.valueOf(accountType.toUpperCase()))
                .build();

        accountRepository.save(account);
        
        return account.getAccountNumber();
    }

    @Override
    public List<Account> listAccounts() {
        return accountRepository
                .findAll()
                .stream()
                .sorted(Comparator.comparing(Account::getAccountNumber))
                .collect(Collectors.toList());
    }

    @Override
    public void deposit(String accountNumber, Double amount, String note) {
        Account account = accountRepository.findByAccountNumber(accountNumber).orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));
        Double newBalance = account.getBalance() + amount;
        account.setBalance(newBalance);
        Transaction transaction = new Transaction
                .TransactionBuilder()
                .accountNumber(account.getAccountNumber())
                .amount(amount)
                .note(note)
                .type(TransactionType.DEPOSIT)
                .id(UUID.randomUUID().toString())
                .timestamp(LocalDateTime.now())
                .build();

        transactionRepository.add(transaction);
    }

    @Override
    public void withdraw(String accountNumber, Double amount, String note) {
        Account account = accountRepository.findByAccountNumber(accountNumber).orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));
        if(account.getBalance().compareTo(amount) < 0) throw new RuntimeException("Insufficient balance: " + account.getBalance());
        Double newBalance = account.getBalance() - amount;
        account.setBalance(newBalance);
        Transaction transaction = new Transaction
                .TransactionBuilder()
                .accountNumber(account.getAccountNumber())
                .amount(amount)
                .note(note)
                .type(TransactionType.WITHDRAW)
                .id(UUID.randomUUID().toString())
                .timestamp(LocalDateTime.now())
                .build();

        transactionRepository.add(transaction);
    }

    private String getAccountNumber() {
        int size = accountRepository.findAll().size() + 1;
        return String.format("AC%06d", size);
    }
}
