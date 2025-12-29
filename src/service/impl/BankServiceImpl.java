package service.impl;

import domain.Account;
import domain.Customer;
import domain.Transaction;
import exceptions.AccountNotFoundException;
import exceptions.InsufficientBalanceException;
import repository.AccountRepository;
import repository.CustomerRepository;
import repository.TransactionRepository;
import service.BankService;
import util.AccountType;
import util.TransactionType;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class BankServiceImpl implements BankService {
    private final AccountRepository accountRepository = new AccountRepository();
    private final TransactionRepository transactionRepository = new TransactionRepository();
    private final CustomerRepository customerRepository = new CustomerRepository();

    @Override
    public String openAccount(String name, String email, String accountType) {
        String customerId = UUID.randomUUID().toString();
        String accountNumber = getAccountNumber();
        Account account = new Account
                .AccountBuilder()
                .accountNumber(accountNumber)
                .customerId(customerId)
                .accountType(AccountType.valueOf(Arrays.stream(accountType.trim().split(" ")).map(String::toUpperCase).collect(Collectors.joining("_"))))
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
        Account account = accountRepository.findByAccountNumber(accountNumber).orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountNumber));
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
        Account account = accountRepository.findByAccountNumber(accountNumber).orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountNumber));
        if(account.getBalance().compareTo(amount) < 0) throw new InsufficientBalanceException("Insufficient balance: " + account.getBalance());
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

    @Override
    public void transfer(String from, String to, Double amount, String note) {
        if(from.equalsIgnoreCase(to)) throw new RuntimeException("Cannot transfer to your own account");
        Account fromAccount = accountRepository.findByAccountNumber(from).orElseThrow(() ->  new AccountNotFoundException("Account not found: " + from));
        Account toAccount = accountRepository.findByAccountNumber(to).orElseThrow(() ->  new AccountNotFoundException("Account not found: " + to));
        if(fromAccount.getBalance() < amount)
            throw new InsufficientBalanceException("Insufficient balance: " + fromAccount.getBalance());
        fromAccount.setBalance(fromAccount.getBalance() - amount);
        toAccount.setBalance(toAccount.getBalance() + amount);
        Transaction transaction1 = new Transaction
                .TransactionBuilder()
                .accountNumber(fromAccount.getAccountNumber())
                .amount(amount)
                .note(note)
                .type(TransactionType.TRANSFER_OUT)
                .id(UUID.randomUUID().toString())
                .timestamp(LocalDateTime.now())
                .build();

        Transaction transaction2 = new Transaction
                .TransactionBuilder()
                .accountNumber(toAccount.getAccountNumber())
                .amount(amount)
                .note(note)
                .type(TransactionType.TRANSFER_IN)
                .id(UUID.randomUUID().toString())
                .timestamp(LocalDateTime.now())
                .build();

        transactionRepository.add(transaction1);
        transactionRepository.add(transaction2);
    }

    @Override
    public List<Transaction> getStatement(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber).orElseThrow(() ->  new AccountNotFoundException("Account not found: " + accountNumber));
        return transactionRepository.findByAccount(account);
    }

    @Override
    public List<Account> searchAccountByCustomerName(String query) {
        String nameQuery = query == null ? "" : query.toLowerCase();
        List<Account> result = new ArrayList<>();
        for(Customer c : customerRepository.findAll()){
            if(c.getName().toLowerCase().contains(nameQuery)) result.addAll(accountRepository.findByCustomerId(c.getId()));
        }
        result.sort(Comparator.comparing(Account::getAccountNumber));
        return result;
    }

    @Override
    public String addCustomer(String name, String email) {
        Customer c = new Customer.CustomerBuilder().email(email).name(name).id(UUID.randomUUID().toString()).build();
        customerRepository.save(c);
        return c.getId();
    }

    private String getAccountNumber() {
        int size = accountRepository.findAll().size() + 1;
        return String.format("AC%06d", size);
    }
}
