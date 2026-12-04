package com.github.derickfelix.bankapplication.service;

import com.github.derickfelix.bankapplication.model.Operation;
import com.github.derickfelix.bankapplication.model.OperationType;
import com.github.derickfelix.bankapplication.repository.OperationRepository;
import com.github.derickfelix.bankapplication.service.event.EventSubject;
import com.github.derickfelix.bankapplication.service.event.Subject;
import com.github.derickfelix.bankapplication.service.transaction.BankTransaction;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class AccountService {

    private final OperationRepository operations;
    private final Map<OperationType, BankTransaction> transactions = new EnumMap<>(OperationType.class);
    private final EventSubject<Operation> events = new EventSubject<>();

    public AccountService(OperationRepository operations, List<BankTransaction> transactions) {
        this.operations = operations;
        transactions.forEach(t -> this.transactions.put(t.type(), t));
    }

    public BigDecimal balanceOf(String accountNumber) {
        return operations.balanceOf(accountNumber);
    }

    public List<Operation> historyOf(String accountNumber) {
        return List.copyOf(operations.findByAccountNumber(accountNumber));
    }

    public Operation perform(OperationType type, String accountNumber, String amountText, String password) {
        BankTransaction transaction = transactions.get(type);
        if (transaction == null) {
            throw new IllegalArgumentException("Unsupported operation: " + type);
        }
        Operation operation = transaction.execute(accountNumber, amountText, password);
        events.notifyObservers(operation);
        return operation;
    }

    public Subject<Operation> operationEvents() {
        return events;
    }
}
