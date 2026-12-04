package com.github.derickfelix.bankapplication.service;

import com.github.derickfelix.bankapplication.repository.CustomerRepository;
import com.github.derickfelix.bankapplication.repository.UserRepository;
import com.github.derickfelix.bankapplication.security.PasswordHasher;
import com.github.derickfelix.bankapplication.security.Session;
import java.util.Optional;

public class AuthenticationService {

    private final UserRepository users;
    private final CustomerRepository customers;
    private final PasswordHasher hasher;

    public AuthenticationService(UserRepository users, CustomerRepository customers, PasswordHasher hasher) {
        this.users = users;
        this.customers = customers;
        this.hasher = hasher;
    }

    public Session login(String usernameOrAccountNumber, String password) {
        if (usernameOrAccountNumber == null || usernameOrAccountNumber.isBlank()
                || password == null || password.isEmpty()) {
            throw new ValidationException("Please enter your username (or account number) and password.");
        }
        String identifier = usernameOrAccountNumber.trim();
        return loginAsEmployee(identifier, password)
                .or(() -> loginAsCustomer(identifier, password))
                .orElseThrow(() -> new AuthenticationException("Credentials provided don't match our records!"));
    }

    private Optional<Session> loginAsEmployee(String username, String password) {
        return users.findByUsername(username)
                .filter(user -> hasher.matches(password, user.getPasswordHash()))
                .map(Session::forUser);
    }

    private Optional<Session> loginAsCustomer(String accountNumber, String password) {
        return customers.findByAccountNumber(accountNumber)
                .filter(customer -> hasher.matches(password, customer.getPasswordHash()))
                .map(Session::forCustomer);
    }
}
