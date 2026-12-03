package com.github.derickfelix.bankapplication.repository;

public interface RepositoryFactory {

    UserRepository userRepository();

    CustomerRepository customerRepository();

    OperationRepository operationRepository();
}
