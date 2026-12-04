package com.github.derickfelix.bankapplication.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.derickfelix.bankapplication.database.DataSeeder;
import com.github.derickfelix.bankapplication.database.H2ConnectionProvider;
import com.github.derickfelix.bankapplication.database.JdbcTemplate;
import com.github.derickfelix.bankapplication.database.SchemaInitializer;
import com.github.derickfelix.bankapplication.model.AccountType;
import com.github.derickfelix.bankapplication.model.Customer;
import com.github.derickfelix.bankapplication.model.Operation;
import com.github.derickfelix.bankapplication.model.OperationType;
import com.github.derickfelix.bankapplication.repository.jdbc.JdbcRepositoryFactory;
import com.github.derickfelix.bankapplication.security.Sha256PasswordHasher;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JdbcRepositoriesIntegrationTest {

    private RepositoryFactory repositories;
    private JdbcTemplate template;

    @BeforeEach
    void setUp() {
        String url = "jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        template = new JdbcTemplate(new H2ConnectionProvider(url, "sa", ""));
        new SchemaInitializer(template).createTables();
        repositories = new JdbcRepositoryFactory(template);
    }

    private Customer customer(String accountNumber) {
        return Customer.builder().name("O'Brien").address("1 Main St").accountNumber(accountNumber)
                .accountType(AccountType.CURRENT).passwordHash("hash").build();
    }

    @Test
    void customer_saveFindUpdateDelete() {
        CustomerRepository customers = repositories.customerRepository();

        Customer saved = customers.save(customer("100-1"));
        customers.save(saved.toBuilder().address("2 Main St").build());

        assertEquals("2 Main St", customers.findById(saved.getId()).orElseThrow().getAddress());
        assertEquals("O'Brien", customers.findByAccountNumber("100-1").orElseThrow().getName());
        assertTrue(customers.deleteById(saved.getId()));
        assertFalse(customers.findById(saved.getId()).isPresent());
    }

    @Test
    void search_byNameOrId_andInjectionIsHarmless() {
        CustomerRepository customers = repositories.customerRepository();
        Customer saved = customers.save(customer("100-1"));
        customers.save(customer("100-2"));

        assertEquals(2, customers.search("brien").size());
        assertEquals(1, customers.search(String.valueOf(saved.getId())).stream()
                .filter(c -> c.getId().equals(saved.getId())).count());
        assertEquals(0, customers.search("x' or '1'='1").size());
    }

    @Test
    void operations_historyAndBalance() {
        OperationRepository operations = repositories.operationRepository();
        LocalDateTime now = LocalDateTime.of(2026, 1, 1, 10, 0);
        operations.save(new Operation(now, "A", new BigDecimal("100.10"), OperationType.DEPOSIT));
        operations.save(new Operation(now.plusHours(1), "A", new BigDecimal("40.05"), OperationType.WITHDRAW));
        operations.save(new Operation(now, "B", new BigDecimal("999"), OperationType.DEPOSIT));

        List<Operation> history = operations.findByAccountNumber("A");

        assertEquals(2, history.size());
        assertEquals(OperationType.WITHDRAW, history.get(1).getType());
        assertEquals(0, new BigDecimal("60.05").compareTo(operations.balanceOf("A")));
        assertEquals(0, BigDecimal.ZERO.compareTo(operations.balanceOf("unknown")));
    }

    @Test
    void seeder_createsDefaultAdministratorOnce() {
        DataSeeder seeder = new DataSeeder(template, new Sha256PasswordHasher(), new Random(1));

        seeder.ensureDefaultAdministrator();
        seeder.ensureDefaultAdministrator();

        assertEquals(1, repositories.userRepository().findAll().size());
        assertTrue(repositories.userRepository().findByUsername("root").orElseThrow().isAdministrator());
    }
}
