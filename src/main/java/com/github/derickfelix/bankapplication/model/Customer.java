package com.github.derickfelix.bankapplication.model;

public final class Customer extends Entity {

    private final String address;
    private final String accountNumber;
    private final AccountType accountType;
    private final String passwordHash;

    private Customer(Builder builder) {
        super(builder.id, builder.name);
        this.address = builder.address;
        this.accountNumber = builder.accountNumber;
        this.accountType = builder.accountType;
        this.passwordHash = builder.passwordHash;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Builder toBuilder() {
        return new Builder().id(getId()).name(getName()).address(address)
                .accountNumber(accountNumber).accountType(accountType).passwordHash(passwordHash);
    }

    public String getAddress() {
        return address;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public static final class Builder {
        private Long id;
        private String name;
        private String address;
        private String accountNumber;
        private AccountType accountType;
        private String passwordHash;

        private Builder() {
        }

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder address(String address) {
            this.address = address;
            return this;
        }

        public Builder accountNumber(String accountNumber) {
            this.accountNumber = accountNumber;
            return this;
        }

        public Builder accountType(AccountType accountType) {
            this.accountType = accountType;
            return this;
        }

        public Builder passwordHash(String passwordHash) {
            this.passwordHash = passwordHash;
            return this;
        }

        public Customer build() {
            requireText(name, "name");
            requireText(address, "address");
            requireText(accountNumber, "account number");
            if (accountType == null) {
                throw new IllegalStateException("account type is required");
            }
            return new Customer(this);
        }
    }
}
