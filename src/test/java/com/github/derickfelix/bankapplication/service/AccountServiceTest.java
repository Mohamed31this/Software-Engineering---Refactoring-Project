package com.github.derickfelix.bankapplication.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.github.derickfelix.bankapplication.model.AccountType;
import com.github.derickfelix.bankapplication.model.Customer;
import com.github.derickfelix.bankapplication.model.Operation;
import com.github.derickfelix.bankapplication.model.OperationType;
import com.github.derickfelix.bankapplication.security.PasswordHasher;
import com.github.derickfelix.bankapplication.security.Sha256PasswordHasher;
import com.github.derickfelix.bankapplication.service.transaction.DepositTransaction;
import com.github.derickfelix.bankapplication.service.transaction.WithdrawTransaction;
import com.github.derickfelix.bankapplication.support.InMemoryRepositories;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AccountServiceTest {

    private static final String ACCOUNT = "123456-789";
    private static final String PASSWORD = "secret";

    private InMemoryRepositories repositories;
    private AccountService service;

    @BeforeEach
    void setUp() {
        repositories = new InMemoryRepositories();
        PasswordHasher hasher = new Sha256PasswordHasher();
        Clock clock = Clock.fixed(Instant.parse("2026-01-15T10:00:00Z"), ZoneOffset.UTC);
        repositories.customerRepository().save(Customer.builder().name("Alice").address("1 Main St")
                .accountNumber(ACCOUNT).accountType(AccountType.CURRENT).passwordHash(hasher.hash(PASSWORD)).build());
        service = new AccountService(repositories.operationRepository(), List.of(
                new DepositTransaction(repositories.customerRepository(), repositories.operationRepository(),
                        hasher, clock),
                new WithdrawTransaction(repositories.customerRepository(), repositories.operationRepository(),
                        hasher, clock)));
    }

    @Test
    @DisplayName("a deposit increases the balance")
    void deposit_increasesBalance() {
        service.perform(OperationType.DEPOSIT, ACCOUNT, "100.50", PASSWORD);

        assertEquals(new BigDecimal("100.50"), service.balanceOf(ACCOUNT));
    }

    @ParameterizedTest(name = "amount \"{0}\" is rejected")
    @ValueSource(strings = {"0", "-1", "-0.01", "abc", "", "10.001"})
    @DisplayName("invalid amounts are rejected (boundary values and invalid partitions)")
    void deposit_invalidAmount_isRejected(String amount) {
        assertThrows(ValidationException.class,
                () -> service.perform(OperationType.DEPOSIT, ACCOUNT, amount, PASSWORD));
        assertEquals(0, repositories.operationRepository().count());
    }

    @Test
    void deposit_wrongPassword_isRejected() {
        assertThrows(AuthenticationException.class,
                () -> service.perform(OperationType.DEPOSIT, ACCOUNT, "10", "wrong"));
        assertEquals(0, repositories.operationRepository().count());
    }

    @Test
    @DisplayName("withdrawing exactly the whole balance is allowed (boundary)")
    void withdraw_exactBalance_isAllowed() {
        service.perform(OperationType.DEPOSIT, ACCOUNT, "50", PASSWORD);

        service.perform(OperationType.WITHDRAW, ACCOUNT, "50.00", PASSWORD);

        assertEquals(0, service.balanceOf(ACCOUNT).compareTo(BigDecimal.ZERO));
    }

    @Test
    @DisplayName("withdrawing one cent more than the balance fails (boundary)")
    void withdraw_moreThanBalance_fails() {
        service.perform(OperationType.DEPOSIT, ACCOUNT, "50", PASSWORD);

        assertThrows(InsufficientFundsException.class,
                () -> service.perform(OperationType.WITHDRAW, ACCOUNT, "50.01", PASSWORD));
        assertEquals(new BigDecimal("50.00"), service.balanceOf(ACCOUNT));
    }

    @Test
    void history_containsSignedAmounts() {
        service.perform(OperationType.DEPOSIT, ACCOUNT, "30", PASSWORD);
        service.perform(OperationType.WITHDRAW, ACCOUNT, "10", PASSWORD);

        List<Operation> history = service.historyOf(ACCOUNT);

        assertEquals(2, history.size());
        assertEquals(new BigDecimal("-10.00"), history.get(1).signedAmount());
    }

    @Test
    @DisplayName("observers are notified of each operation and can detach")
    void observers_areNotified() {
        List<Operation> received = new ArrayList<>();
        com.github.derickfelix.bankapplication.service.event.Observer<Operation> observer = received::add;
        service.operationEvents().attach(observer);

        service.perform(OperationType.DEPOSIT, ACCOUNT, "5", PASSWORD);
        service.operationEvents().detach(observer);
        service.perform(OperationType.DEPOSIT, ACCOUNT, "5", PASSWORD);

        assertEquals(1, received.size());
        assertEquals(OperationType.DEPOSIT, received.get(0).getType());
    }

    @Test
    void failedOperation_doesNotNotifyObservers() {
        List<Operation> received = new ArrayList<>();
        service.operationEvents().attach(received::add);

        assertThrows(InsufficientFundsException.class,
                () -> service.perform(OperationType.WITHDRAW, ACCOUNT, "1", PASSWORD));

        assertEquals(0, received.size());
    }
}
