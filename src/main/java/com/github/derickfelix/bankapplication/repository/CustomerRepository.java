package com.github.derickfelix.bankapplication.repository;

import com.github.derickfelix.bankapplication.model.Customer;
import java.util.Optional;

public interface CustomerRepository extends Repository<Customer, Long>, Searchable<Customer> {

    Optional<Customer> findByAccountNumber(String accountNumber);
}
