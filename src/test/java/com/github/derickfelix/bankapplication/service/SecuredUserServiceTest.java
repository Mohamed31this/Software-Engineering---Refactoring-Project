package com.github.derickfelix.bankapplication.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.github.derickfelix.bankapplication.model.Role;
import com.github.derickfelix.bankapplication.model.User;
import com.github.derickfelix.bankapplication.security.Session;
import com.github.derickfelix.bankapplication.security.Sha256PasswordHasher;
import com.github.derickfelix.bankapplication.support.InMemoryRepositories;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SecuredUserServiceTest {

    private UserServiceImpl realService;
    private User admin;
    private User standard;

    @BeforeEach
    void setUp() {
        realService = new UserServiceImpl(new InMemoryRepositories().userRepository(), new Sha256PasswordHasher());
        admin = realService.save(new UserForm(null, "Admin", "root", Role.ADMINISTRATOR, "admin"));
        standard = realService.save(new UserForm(null, "Joe", "joe", Role.STANDARD, "123"));
    }

    @Test
    void standardUser_canCreateStandardUser() {
        UserService proxy = new SecuredUserService(realService, Session.forUser(standard));

        assertDoesNotThrow(() -> proxy.save(new UserForm(null, "New", "new", Role.STANDARD, "p")));
    }

    @Test
    void standardUser_cannotCreateAdministrator() {
        UserService proxy = new SecuredUserService(realService, Session.forUser(standard));

        assertThrows(AccessDeniedException.class,
                () -> proxy.save(new UserForm(null, "Evil", "evil", Role.ADMINISTRATOR, "p")));
    }

    @Test
    void standardUser_cannotEditOrDelete() {
        UserService proxy = new SecuredUserService(realService, Session.forUser(standard));

        assertThrows(AccessDeniedException.class,
                () -> proxy.save(new UserForm(admin.getId(), "Hacked", "root", Role.STANDARD, null)));
        assertThrows(AccessDeniedException.class, () -> proxy.delete(admin));
        assertEquals(2, realService.search("").size());
    }

    @Test
    void administrator_canDeleteOthersButNotHimself() {
        UserService proxy = new SecuredUserService(realService, Session.forUser(admin));

        assertThrows(AccessDeniedException.class, () -> proxy.delete(admin));
        proxy.delete(standard);

        assertEquals(1, realService.search("").size());
    }

    @Test
    void duplicateUsername_isRejectedByRealService() {
        UserService proxy = new SecuredUserService(realService, Session.forUser(admin));

        assertThrows(ValidationException.class,
                () -> proxy.save(new UserForm(null, "Other", "joe", Role.STANDARD, "p")));
    }
}
