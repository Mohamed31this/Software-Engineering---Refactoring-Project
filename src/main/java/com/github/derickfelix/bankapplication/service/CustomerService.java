package com.github.derickfelix.bankapplication.service;

import com.github.derickfelix.bankapplication.model.Customer;
import com.github.derickfelix.bankapplication.repository.CustomerRepository;
import com.github.derickfelix.bankapplication.security.PasswordHasher;
import com.github.derickfelix.bankapplication.service.event.DataChanged;
import com.github.derickfelix.bankapplication.service.event.EventSubject;
import com.github.derickfelix.bankapplication.service.event.Subject;
import java.util.List;

public class CustomerService {

    private final CustomerRepository customers;
    private final PasswordHasher hasher;
    private final EventSubject<DataChanged<Customer>> events = new EventSubject<>();

    public CustomerService(CustomerRepository customers, PasswordHasher hasher) {
        this.customers = customers;
        this.hasher = hasher;
    }

    public List<Customer> search(String term) {
        return List.copyOf(customers.search(term));
    }

    public Customer save(CustomerForm form) {
        Customer customer = toCustomer(form);
        ensureAccountNumberIsFree(customer);
        Customer saved = customers.save(customer);
        events.notifyObservers(new DataChanged<>(DataChanged.Kind.SAVED, saved));
        return saved;
    }

    public void delete(Customer customer) {
        if (customers.deleteById(customer.getId())) {
            events.notifyObservers(new DataChanged<>(DataChanged.Kind.DELETED, customer));
        }
    }

    public Subject<DataChanged<Customer>> changes() {
        return events;
    }

    private Customer toCustomer(CustomerForm form) {
        Customer.Builder builder = Customer.builder()
                .id(form.id())
                .name(Validation.requireText(form.name(), "Name"))
                .address(Validation.requireText(form.address(), "Address"))
                .accountNumber(Validation.requireText(form.accountNumber(), "Account number"))
                .accountType(Validation.requireValue(form.accountType(), "Account type"));
        if (form.id() == null) {
            builder.passwordHash(hasher.hash(Validation.requireText(form.password(), "Password")));
        }
        return builder.build();
    }

    private void ensureAccountNumberIsFree(Customer customer) {
        customers.findByAccountNumber(customer.getAccountNumber())
                .filter(existing -> !existing.getId().equals(customer.getId()))
                .ifPresent(existing -> {
                    throw new ValidationException("Account number " + customer.getAccountNumber()
                            + " is already in use!");
                });
    }
}
