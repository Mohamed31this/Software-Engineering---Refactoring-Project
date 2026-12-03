package com.github.derickfelix.bankapplication.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public final class Operation {

    private final LocalDateTime createdAt;
    private final String accountNumber;
    private final BigDecimal amount;
    private final OperationType type;

    public Operation(LocalDateTime createdAt, String accountNumber, BigDecimal amount, OperationType type) {
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.accountNumber = Objects.requireNonNull(accountNumber, "accountNumber");
        this.amount = Objects.requireNonNull(amount, "amount");
        this.type = Objects.requireNonNull(type, "type");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public OperationType getType() {
        return type;
    }

    public BigDecimal signedAmount() {
        return type == OperationType.WITHDRAW ? amount.negate() : amount;
    }
}
