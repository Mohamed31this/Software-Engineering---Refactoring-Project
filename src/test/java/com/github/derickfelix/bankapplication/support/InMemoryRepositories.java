package com.github.derickfelix.bankapplication.support;

import com.github.derickfelix.bankapplication.model.Customer;
import com.github.derickfelix.bankapplication.model.Operation;
import com.github.derickfelix.bankapplication.model.User;
import com.github.derickfelix.bankapplication.repository.CustomerRepository;
import com.github.derickfelix.bankapplication.repository.OperationRepository;
import com.github.derickfelix.bankapplication.repository.RepositoryFactory;
import com.github.derickfelix.bankapplication.repository.UserRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryRepositories implements RepositoryFactory {

    private final InMemoryUsers users = new InMemoryUsers();
    private final InMemoryCustomers customers = new InMemoryCustomers();
    private final InMemoryOperations operations = new InMemoryOperations();

    @Override
    public InMemoryUsers userRepository() {
        return users;
    }

    @Override
    public InMemoryCustomers customerRepository() {
        return customers;
    }

    @Override
    public InMemoryOperations operationRepository() {
        return operations;
    }

    public static class InMemoryUsers implements UserRepository {
        private final Map<Long, User> rows = new LinkedHashMap<>();
        private long nextId = 1;

        @Override
        public List<User> findAll() {
            return new ArrayList<>(rows.values());
        }

        @Override
        public Optional<User> findById(Long id) {
            return Optional.ofNullable(rows.get(id));
        }

        @Override
        public Optional<User> findByUsername(String username) {
            return rows.values().stream().filter(u -> u.getUsername().equals(username)).findFirst();
        }

        @Override
        public List<User> search(String term) {
            String t = term == null ? "" : term.toUpperCase();
            return rows.values().stream().filter(u -> u.getName().toUpperCase().contains(t)).toList();
        }

        @Override
        public User save(User user) {
            User saved = user.isNew() ? user.toBuilder().id(nextId++).build()
                    : user.toBuilder().passwordHash(rows.get(user.getId()).getPasswordHash()).build();
            rows.put(saved.getId(), saved);
            return saved;
        }

        @Override
        public void updatePassword(Long id, String passwordHash) {
            rows.computeIfPresent(id, (k, u) -> u.toBuilder().passwordHash(passwordHash).build());
        }

        @Override
        public boolean deleteById(Long id) {
            return rows.remove(id) != null;
        }
    }

    public static class InMemoryCustomers implements CustomerRepository {
        private final Map<Long, Customer> rows = new LinkedHashMap<>();
        private long nextId = 1;

        @Override
        public List<Customer> findAll() {
            return new ArrayList<>(rows.values());
        }

        @Override
        public Optional<Customer> findById(Long id) {
            return Optional.ofNullable(rows.get(id));
        }

        @Override
        public Optional<Customer> findByAccountNumber(String accountNumber) {
            return rows.values().stream().filter(c -> c.getAccountNumber().equals(accountNumber)).findFirst();
        }

        @Override
        public List<Customer> search(String term) {
            String t = term == null ? "" : term.toUpperCase();
            return rows.values().stream().filter(c -> c.getName().toUpperCase().contains(t)).toList();
        }

        @Override
        public Customer save(Customer customer) {
            Customer saved = customer.isNew() ? customer.toBuilder().id(nextId++).build()
                    : customer.toBuilder().passwordHash(rows.get(customer.getId()).getPasswordHash()).build();
            rows.put(saved.getId(), saved);
            return saved;
        }

        @Override
        public boolean deleteById(Long id) {
            return rows.remove(id) != null;
        }
    }

    public static class InMemoryOperations implements OperationRepository {
        private final List<Operation> rows = new ArrayList<>();

        @Override
        public void save(Operation operation) {
            rows.add(operation);
        }

        @Override
        public List<Operation> findByAccountNumber(String accountNumber) {
            return rows.stream().filter(o -> o.getAccountNumber().equals(accountNumber))
                    .sorted(Comparator.comparing(Operation::getCreatedAt)).toList();
        }

        @Override
        public BigDecimal balanceOf(String accountNumber) {
            return findByAccountNumber(accountNumber).stream()
                    .map(Operation::signedAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        public int count() {
            return rows.size();
        }
    }
}
