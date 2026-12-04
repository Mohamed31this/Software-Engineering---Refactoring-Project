package com.github.derickfelix.bankapplication.service.transaction;

import com.github.derickfelix.bankapplication.model.Customer;
import com.github.derickfelix.bankapplication.model.Operation;
import com.github.derickfelix.bankapplication.model.OperationType;
import com.github.derickfelix.bankapplication.repository.CustomerRepository;
import com.github.derickfelix.bankapplication.repository.OperationRepository;
import com.github.derickfelix.bankapplication.security.PasswordHasher;
import com.github.derickfelix.bankapplication.service.AuthenticationException;
import com.github.derickfelix.bankapplication.service.MoneyParser;
import com.github.derickfelix.bankapplication.service.ValidationException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;

public abstract class BankTransaction {

    private final CustomerRepository customers;
    private final OperationRepository operations;
    private final PasswordHasher hasher;
    private final Clock clock;

    protected BankTransaction(CustomerRepository customers, OperationRepository operations,
                              PasswordHasher hasher, Clock clock) {
        this.customers = customers;
        this.operations = operations;
        this.hasher = hasher;
        this.clock = clock;
    }

    public final Operation execute(String accountNumber, String amountText, String password) {
        BigDecimal amount = MoneyParser.parsePositive(amountText);
        verifyPassword(accountNumber, password);
        checkBusinessRules(accountNumber, amount);
        Operation operation = new Operation(LocalDateTime.now(clock), accountNumber, amount, type());
        operations.save(operation);
        return operation;
    }

    public abstract OperationType type();

    protected void checkBusinessRules(String accountNumber, BigDecimal amount) {
    }

    protected final OperationRepository operations() {
        return operations;
    }

    private void verifyPassword(String accountNumber, String password) {
        if (password == null || password.isEmpty()) {
            throw new ValidationException("Please enter your password to confirm the operation.");
        }
        Customer customer = customers.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AuthenticationException("Unknown account " + accountNumber + "."));
        if (!hasher.matches(password, customer.getPasswordHash())) {
            throw new AuthenticationException("Could not perform the operation: invalid password.");
        }
    }
}
