package com.github.derickfelix.bankapplication;

import com.github.derickfelix.bankapplication.database.AppConfig;
import com.github.derickfelix.bankapplication.database.DataSeeder;
import com.github.derickfelix.bankapplication.database.H2ConnectionProvider;
import com.github.derickfelix.bankapplication.database.JdbcTemplate;
import com.github.derickfelix.bankapplication.database.SchemaInitializer;
import com.github.derickfelix.bankapplication.export.CsvExportFormat;
import com.github.derickfelix.bankapplication.export.ExportFormat;
import com.github.derickfelix.bankapplication.export.HtmlExportFormat;
import com.github.derickfelix.bankapplication.export.TableExporter;
import com.github.derickfelix.bankapplication.repository.RepositoryFactory;
import com.github.derickfelix.bankapplication.repository.jdbc.JdbcRepositoryFactory;
import com.github.derickfelix.bankapplication.security.PasswordHasher;
import com.github.derickfelix.bankapplication.security.Session;
import com.github.derickfelix.bankapplication.security.Sha256PasswordHasher;
import com.github.derickfelix.bankapplication.service.AccountService;
import com.github.derickfelix.bankapplication.service.AuthenticationService;
import com.github.derickfelix.bankapplication.service.CustomerService;
import com.github.derickfelix.bankapplication.service.SecuredUserService;
import com.github.derickfelix.bankapplication.service.UserService;
import com.github.derickfelix.bankapplication.service.UserServiceImpl;
import com.github.derickfelix.bankapplication.service.transaction.DepositTransaction;
import com.github.derickfelix.bankapplication.service.transaction.WithdrawTransaction;
import java.time.Clock;
import java.util.List;
import java.util.Random;

public final class AppContext {

    private final AuthenticationService authenticationService;
    private final AccountService accountService;
    private final CustomerService customerService;
    private final UserService userService;
    private final TableExporter exporter = new TableExporter();
    private final List<ExportFormat> exportFormats = List.of(new CsvExportFormat(), new HtmlExportFormat());

    public AppContext(RepositoryFactory repositories, PasswordHasher hasher, Clock clock) {
        this.authenticationService = new AuthenticationService(
                repositories.userRepository(), repositories.customerRepository(), hasher);
        this.accountService = new AccountService(repositories.operationRepository(), List.of(
                new DepositTransaction(repositories.customerRepository(), repositories.operationRepository(),
                        hasher, clock),
                new WithdrawTransaction(repositories.customerRepository(), repositories.operationRepository(),
                        hasher, clock)));
        this.customerService = new CustomerService(repositories.customerRepository(), hasher);
        this.userService = new UserServiceImpl(repositories.userRepository(), hasher);
    }

    public static AppContext createDefault() {
        AppConfig config = AppConfig.getInstance();
        JdbcTemplate template = new JdbcTemplate(H2ConnectionProvider.fromConfig(config));
        PasswordHasher hasher = new Sha256PasswordHasher();
        new SchemaInitializer(template).createTables();
        DataSeeder seeder = new DataSeeder(template, hasher, new Random());
        seeder.ensureDefaultAdministrator();
        if (config.seedDemoData()) {
            seeder.seedDemoDataIfEmpty();
        }
        return new AppContext(new JdbcRepositoryFactory(template), hasher, Clock.systemDefaultZone());
    }

    public AuthenticationService authenticationService() {
        return authenticationService;
    }

    public AccountService accountService() {
        return accountService;
    }

    public CustomerService customerService() {
        return customerService;
    }

    public UserService userServiceFor(Session session) {
        return new SecuredUserService(userService, session);
    }

    public TableExporter exporter() {
        return exporter;
    }

    public List<ExportFormat> exportFormats() {
        return exportFormats;
    }
}
