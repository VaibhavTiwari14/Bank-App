package domain;

import util.AccountType;

public class Account {

    private final String accountNumber;
    private final String customerId;
    private Double balance;
    private final AccountType accountType;

    private Account(AccountBuilder builder) {
        this.accountNumber = builder.accountNumber;
        this.customerId = builder.customerId;
        this.balance = builder.balance;
        this.accountType = builder.accountType;
    }

    // Getters
    public String getAccountNumber() { return accountNumber; }
    public String getCustomerId() { return customerId; }
    public Double getBalance() { return balance; }
    public AccountType getAccountType() { return accountType; }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    // ===========================
    //        BUILDER CLASS
    // ===========================
    public static class AccountBuilder {

        private String accountNumber;
        private String customerId;
        private Double balance = 0.0; // default balance
        private AccountType accountType;

        public AccountBuilder accountNumber(String accountNumber) {
            this.accountNumber = accountNumber;
            return this;
        }

        public AccountBuilder customerId(String customerId) {
            this.customerId = customerId;
            return this;
        }

        public AccountBuilder balance(Double balance) {
            this.balance = balance;
            return this;
        }

        public AccountBuilder accountType(AccountType accountType) {
            this.accountType = accountType;
            return this;
        }

        private void validate() {
            if (accountNumber == null || accountNumber.isBlank()) {
                throw new IllegalArgumentException("Account number cannot be null or blank");
            }
            if (customerId == null || customerId.isBlank()) {
                throw new IllegalArgumentException("Customer ID cannot be null or blank");
            }
            if (balance == null || balance < 0) {
                throw new IllegalArgumentException("Balance cannot be null or negative");
            }
            if (accountType == null) {
                throw new IllegalArgumentException("Account type must be provided");
            }
        }

        public Account build() {
            validate();
            return new Account(this);
        }
    }

    @Override
    public String toString() {
        return "Account{" +
                "accountNumber='" + accountNumber + '\'' +
                ", customerId='" + customerId + '\'' +
                ", balance=" + balance +
                ", accountType=" + accountType +
                '}';
    }
}
