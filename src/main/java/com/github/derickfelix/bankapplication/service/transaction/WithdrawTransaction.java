package com.github.derickfelix.bankapplication.service.transaction;

import com.github.derickfelix.bankapplication.model.OperationType;
import com.github.derickfelix.bankapplication.repository.CustomerRepository;
import com.github.derickfelix.bankapplication.repository.OperationRepository;
import com.github.derickfelix.bankapplication.security.PasswordHasher;
import com.github.derickfelix.bankapplication.service.InsufficientFundsException;
import java.math.BigDecimal;
import java.time.Clock;

public class WithdrawTransaction extends BankTransaction {

    public WithdrawTransaction(CustomerRepository customers, OperationRepository operations,
                               PasswordHasher hasher, Clock clock) {
        super(customers, operations, hasher, clock);
    }

    @Override
    public OperationType type() {
        return OperationType.WITHDRAW;
    }

    @Override
    protected void checkBusinessRules(String accountNumber, BigDecimal amount) {
        BigDecimal balance = operations().balanceOf(accountNumber);
        if (balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException("Could not perform this operation: not enough money (balance "
                    + balance + ").");
        }
    }
}
