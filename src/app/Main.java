package app;

import service.BankService;
import service.impl.BankServiceImpl;

import java.lang.reflect.AccessFlag;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("Welcome to Console Bank");
        boolean running = true;
        BankService bankService = new BankServiceImpl();
        try(Scanner sc = new Scanner(System.in)){
            while (running) {
                System.out.println("""
                Select an Option below
                1.) Open an Account
                2.) Deposit Money
                3.) Withdraw Money
                4.) Transfer
                5.) Account Statement
                6.) List Accounts
                7.) Search Accounts by Customer Name
                0.) Exit
               """);
                System.out.println("Choose: ");
                String input = sc.nextLine().trim();
                System.out.println("Your choice : "+ input);
                switch (input.toLowerCase()){
                    case "0" -> running = false;
                    case "1" -> openAccount(sc, bankService);
                    case "2" -> deposit(sc, bankService);
                    case "3" -> withdraw(sc, bankService);
                    case "4" -> transfer(sc, bankService);
                    case "5" -> statement(sc, bankService);
                    case "6" -> listAccounts(sc, bankService);
                    case "7" -> searchAccounts(sc, bankService);
                    default -> {
                        System.out.println("Unknown option selected : " + input);
                    }
                }
            }
        }
    }

    private static void openAccount(Scanner sc, BankService bankService) {
        System.out.print("Customer name: ");
        String name = sc.nextLine().trim();
        System.out.print("Customer email: ");
        String email = sc.nextLine().trim();
        System.out.print("""
                Account Type:
                    SAVINGS,
                    CURRENT,
                    FIXED_DEPOSIT,
                    RECURRING_DEPOSIT,
                    LOAN,
                    SALARY
                """);
        String type = sc.nextLine().trim();
        System.out.print("Initial deposit (optional, blank for 0): ");
        String amountStr = sc.nextLine().trim();
        double initialAmount = Double.parseDouble(amountStr);
        String accountNumber = bankService.openAccount(name,email,type);
        String customerId = bankService.addCustomer(name, email);
        if (initialAmount  > 0){
            bankService.deposit(accountNumber, initialAmount, "Deposit");
        }
        System.out.println("Account opened: " + accountNumber);
    }

    private static void deposit(Scanner sc, BankService bankService) {
        System.out.println("Account Number: ");
        String accountNumber = sc.nextLine().trim();
        System.out.println("Amount: ");
        String amountStr = sc.nextLine().trim();
        Double amount = Double.valueOf(amountStr);
        bankService.deposit(accountNumber, amount, "Deposit");
        System.out.println("Deposited");
    }

    private static void withdraw(Scanner sc, BankService bankService) {
        System.out.println("Account Number: ");
        String accountNumber = sc.nextLine().trim();
        System.out.println("Withdrawal Amount: ");
        String amountStr = sc.nextLine().trim();
        Double amount = Double.valueOf(amountStr);
        bankService.withdraw(accountNumber, amount, "Withdraw");
        System.out.println("Withdrawn");
    }

    private static void transfer(Scanner sc, BankService bankService) {
        System.out.println("From Account: ");
        String from = sc.nextLine().trim();
        System.out.println("To Amount: ");
        String to = sc.nextLine().trim();
        System.out.println("Transfer Amount: ");
        String amountStr = sc.nextLine().trim();
        Double amount = Double.valueOf(amountStr);
        bankService.transfer(from, to, amount, "Transfer");
        System.out.println("Transferred");
    }

    private static void statement(Scanner sc, BankService bankService) {
        System.out.println("Account Number: ");
        String accountNumber = sc.nextLine().trim();
        System.out.println("Statement generated");
        bankService.getStatement(accountNumber).forEach((transaction) -> System.out.println(transaction.toString()));
    }

    private static void listAccounts(Scanner sc, BankService bankService) {
        bankService.listAccounts().forEach(
                account -> System.out.println(account.toString())
        );
    }

    private static void searchAccounts(Scanner sc, BankService bankService) {
        System.out.println("Customer name contains: ");
        String query = sc.nextLine().trim();
        bankService.searchAccountByCustomerName(query).forEach((account -> System.out.println(account.toString())));
    }
}
