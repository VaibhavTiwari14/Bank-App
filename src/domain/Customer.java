package domain;

public class Customer {

    private final String id;
    private final String name;
    private final String email;

    private Customer(CustomerBuilder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.email = builder.email;
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    // ===========================
    //        BUILDER CLASS
    // ===========================
    public static class CustomerBuilder {

        private String id;
        private String name;
        private String email;

        public CustomerBuilder id(String id) {
            this.id = id;
            return this;
        }

        public CustomerBuilder name(String name) {
            this.name = name;
            return this;
        }

        public CustomerBuilder email(String email) {
            this.email = email;
            return this;
        }

        private void validate() {
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("Customer ID cannot be null or blank");
            }
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Customer name cannot be null or blank");
            }
            if (email == null || email.isBlank()) {
                throw new IllegalArgumentException("Customer email cannot be null or blank");
            }
            if (!email.contains("@")) {
                throw new IllegalArgumentException("Invalid email format");
            }
        }

        public Customer build() {
            validate();
            return new Customer(this);
        }
    }
}
