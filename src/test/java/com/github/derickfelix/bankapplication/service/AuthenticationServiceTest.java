package com.github.derickfelix.bankapplication.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.derickfelix.bankapplication.model.AccountType;
import com.github.derickfelix.bankapplication.model.Customer;
import com.github.derickfelix.bankapplication.model.Role;
import com.github.derickfelix.bankapplication.model.User;
import com.github.derickfelix.bankapplication.security.PasswordHasher;
import com.github.derickfelix.bankapplication.security.Session;
import com.github.derickfelix.bankapplication.security.Sha256PasswordHasher;
import com.github.derickfelix.bankapplication.support.InMemoryRepositories;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthenticationServiceTest {

    private AuthenticationService service;

    @BeforeEach
    void setUp() {
        InMemoryRepositories repositories = new InMemoryRepositories();
        PasswordHasher hasher = new Sha256PasswordHasher();
        repositories.userRepository().save(User.builder().name("Admin User").username("root")
                .passwordHash(hasher.hash("admin")).role(Role.ADMINISTRATOR).build());
        repositories.customerRepository().save(Customer.builder().name("Bob").address("x")
                .accountNumber("111-222").accountType(AccountType.SAVINGS).passwordHash(hasher.hash("123456")).build());
        service = new AuthenticationService(repositories.userRepository(), repositories.customerRepository(), hasher);
    }

    @Test
    void employee_canLogin() {
        Session session = service.login("root", "admin");

        assertTrue(session.isEmployee());
        assertTrue(session.isAdministrator());
    }

    @Test
    void customer_canLoginWithAccountNumber() {
        Session session = service.login("111-222", "123456");

        assertFalse(session.isEmployee());
        assertEquals("Bob", session.displayName());
    }

    @Test
    void wrongPassword_isRejected() {
        assertThrows(AuthenticationException.class, () -> service.login("root", "nope"));
    }

    @Test
    void sqlInjectionAttempt_isJustAnUnknownUser() {
        assertThrows(AuthenticationException.class, () -> service.login("root' or '1'='1", "x"));
    }

    @Test
    void emptyFields_areRejected() {
        assertThrows(ValidationException.class, () -> service.login(" ", "admin"));
        assertThrows(ValidationException.class, () -> service.login("root", ""));
    }
}
