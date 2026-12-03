package com.github.derickfelix.bankapplication.security;

import com.github.derickfelix.bankapplication.model.Customer;
import com.github.derickfelix.bankapplication.model.User;
import java.util.Objects;
import java.util.Optional;

public final class Session {

    private final User user;
    private final Customer customer;

    private Session(User user, Customer customer) {
        this.user = user;
        this.customer = customer;
    }

    public static Session forUser(User user) {
        return new Session(Objects.requireNonNull(user), null);
    }

    public static Session forCustomer(Customer customer) {
        return new Session(null, Objects.requireNonNull(customer));
    }

    public Optional<User> user() {
        return Optional.ofNullable(user);
    }

    public Optional<Customer> customer() {
        return Optional.ofNullable(customer);
    }

    public boolean isEmployee() {
        return user != null;
    }

    public boolean isAdministrator() {
        return user != null && user.isAdministrator();
    }

    public String displayName() {
        return isEmployee() ? user.getName() : customer.getName();
    }
}
