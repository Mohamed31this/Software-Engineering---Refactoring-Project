package com.github.derickfelix.bankapplication.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.derickfelix.bankapplication.model.AccountType;
import com.github.derickfelix.bankapplication.model.Customer;
import com.github.derickfelix.bankapplication.security.Sha256PasswordHasher;
import com.github.derickfelix.bankapplication.service.event.DataChanged;
import com.github.derickfelix.bankapplication.support.InMemoryRepositories;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CustomerServiceTest {

    private CustomerService service;

    @BeforeEach
    void setUp() {
        service = new CustomerService(new InMemoryRepositories().customerRepository(), new Sha256PasswordHasher());
    }

    private static CustomerForm newCustomer(String accountNumber) {
        return new CustomerForm(null, "Alice", "1 Main St", accountNumber, AccountType.CURRENT, "pwd");
    }

    @Test
    void save_newCustomer_getsIdAndHashedPassword() {
        Customer saved = service.save(newCustomer("A-1"));

        assertNotNull(saved.getId());
        assertEquals(64, saved.getPasswordHash().length());
    }

    @Test
    void save_duplicateAccountNumber_isRejected() {
        service.save(newCustomer("A-1"));

        assertThrows(ValidationException.class, () -> service.save(newCustomer("A-1")));
    }

    @Test
    void edit_keepingSameAccountNumber_isAllowed() {
        Customer saved = service.save(newCustomer("A-1"));

        Customer edited = service.save(new CustomerForm(saved.getId(), "Alice B.", "2 Main St", "A-1",
                AccountType.SAVINGS, null));

        assertEquals("Alice B.", edited.getName());
        assertEquals(AccountType.SAVINGS, edited.getAccountType());
    }

    @Test
    void missingFields_areRejected() {
        assertThrows(ValidationException.class,
                () -> service.save(new CustomerForm(null, "", "x", "A-2", AccountType.CURRENT, "p")));
        assertThrows(ValidationException.class,
                () -> service.save(new CustomerForm(null, "n", "x", "A-2", null, "p")));
        assertThrows(ValidationException.class,
                () -> service.save(new CustomerForm(null, "n", "x", "A-2", AccountType.CURRENT, "")));
    }

    @Test
    void saveAndDelete_notifyObservers() {
        List<DataChanged<Customer>> events = new ArrayList<>();
        service.changes().attach(events::add);

        Customer saved = service.save(newCustomer("A-1"));
        service.delete(saved);

        assertEquals(2, events.size());
        assertEquals(DataChanged.Kind.DELETED, events.get(1).kind());
        assertTrue(service.search("").isEmpty());
    }
}
