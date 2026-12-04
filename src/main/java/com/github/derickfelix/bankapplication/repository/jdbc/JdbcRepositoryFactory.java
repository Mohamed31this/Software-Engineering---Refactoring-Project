package com.github.derickfelix.bankapplication.repository.jdbc;

import com.github.derickfelix.bankapplication.database.JdbcTemplate;
import com.github.derickfelix.bankapplication.repository.CustomerRepository;
import com.github.derickfelix.bankapplication.repository.OperationRepository;
import com.github.derickfelix.bankapplication.repository.RepositoryFactory;
import com.github.derickfelix.bankapplication.repository.UserRepository;

public class JdbcRepositoryFactory implements RepositoryFactory {

    private final UserRepository users;
    private final CustomerRepository customers;
    private final OperationRepository operations;

    public JdbcRepositoryFactory(JdbcTemplate template) {
        this.users = new JdbcUserRepository(template);
        this.customers = new JdbcCustomerRepository(template);
        this.operations = new JdbcOperationRepository(template);
    }

    @Override
    public UserRepository userRepository() {
        return users;
    }

    @Override
    public CustomerRepository customerRepository() {
        return customers;
    }

    @Override
    public OperationRepository operationRepository() {
        return operations;
    }
}
