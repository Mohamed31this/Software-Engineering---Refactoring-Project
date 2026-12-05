package com.github.derickfelix.bankapplication.service.transaction;

import com.github.derickfelix.bankapplication.model.OperationType;
import com.github.derickfelix.bankapplication.repository.CustomerRepository;
import com.github.derickfelix.bankapplication.repository.OperationRepository;
import com.github.derickfelix.bankapplication.security.PasswordHasher;
import java.time.Clock;

public class DepositTransaction extends BankTransaction {

    public DepositTransaction(CustomerRepository customers, OperationRepository operations,
                              PasswordHasher hasher, Clock clock) {
        super(customers, operations, hasher, clock);
    }

    @Override
    public OperationType type() {
        return OperationType.DEPOSIT;
    }
}
