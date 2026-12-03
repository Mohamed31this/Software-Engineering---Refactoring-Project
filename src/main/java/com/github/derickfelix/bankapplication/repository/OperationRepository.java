package com.github.derickfelix.bankapplication.repository;

import com.github.derickfelix.bankapplication.model.Operation;
import java.math.BigDecimal;
import java.util.List;

public interface OperationRepository {

    void save(Operation operation);

    List<Operation> findByAccountNumber(String accountNumber);

    BigDecimal balanceOf(String accountNumber);
}
