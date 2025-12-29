package domain;

import util.TransactionType;

import java.time.LocalDateTime;

public class Transaction {

    private final String id;
    private final String accountNumber;
    private final Double amount;
    private final LocalDateTime timestamp;
    private final String note;
    private final TransactionType type;

    private Transaction(TransactionBuilder builder) {
        this.id = builder.id;
        this.accountNumber = builder.accountNumber;
        this.amount = builder.amount;
        this.timestamp = builder.timestamp;
        this.note = builder.note;
        this.type = builder.type;
    }

    // Getters
    public String getId() { return id; }
    public String getAccountNumber() { return accountNumber; }
    public Double getAmount() { return amount; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getNote() { return note; }
    public TransactionType getType() { return type; }

    @Override
    public String toString() {
        return "Transaction{" +
                "id='" + id + '\'' +
                ", accountNumber='" + accountNumber + '\'' +
                ", amount=" + amount +
                ", timestamp=" + timestamp +
                ", note='" + note + '\'' +
                ", type=" + type +
                '}';
    }

    // ===========================
    //        BUILDER CLASS
    // ===========================
    public static class TransactionBuilder {

        private String id;
        private String accountNumber;
        private Double amount;
        private LocalDateTime timestamp = LocalDateTime.now(); // default: now
        private String note;
        private TransactionType type;

        public TransactionBuilder id(String id) {
            this.id = id;
            return this;
        }

        public TransactionBuilder accountNumber(String accountNumber) {
            this.accountNumber = accountNumber;
            return this;
        }

        public TransactionBuilder amount(Double amount) {
            this.amount = amount;
            return this;
        }

        public TransactionBuilder timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public TransactionBuilder note(String note) {
            this.note = note;
            return this;
        }

        public TransactionBuilder type(TransactionType type) {
            this.type = type;
            return this;
        }

        private void validate() {
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("Transaction ID cannot be null or blank");
            }
            if (accountNumber == null || accountNumber.isBlank()) {
                throw new IllegalArgumentException("Account number cannot be null or blank");
            }
            if (amount == null || amount <= 0) {
                throw new IllegalArgumentException("Transaction amount must be positive");
            }
            if (timestamp == null) {
                throw new IllegalArgumentException("Timestamp cannot be null");
            }
            if (type == null) {
                throw new IllegalArgumentException("Transaction type must be provided");
            }
        }

        public Transaction build() {
            validate();
            return new Transaction(this);
        }
    }
}
