package com.github.derickfelix.bankapplication.database;

import com.github.derickfelix.bankapplication.model.AccountType;
import com.github.derickfelix.bankapplication.model.Role;
import com.github.derickfelix.bankapplication.security.PasswordHasher;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DataSeeder {

    static final String DEFAULT_ADMIN_USERNAME = "root";
    static final String DEFAULT_ADMIN_PASSWORD = "admin";
    private static final String DEMO_PASSWORD = "123456";
    private static final int DEMO_USERS = 100;
    private static final int DEMO_CUSTOMERS = 1000;

    private static final String[] MALE_NAMES = {
        "Jeff", "Abel", "Daron", "Lenard", "Reinaldo", "Earnest", "Gilberto", "Thaddeus", "Rafael",
        "Leland", "Nickolas", "Jon", "Houston", "Jason", "Archie", "David", "Nick", "Stefan", "Ellis",
        "Bob", "Julio", "Raymond", "Xavier", "Clark", "Silas", "Terry", "Everett", "Benjamin", "Adam"
    };
    private static final String[] FEMALE_NAMES = {
        "Eladia", "Phylicia", "Karey", "Lissa", "Shela", "Estrella", "Vallie", "Tonda", "Noreen", "Susan",
        "Garnet", "Trina", "Lyla", "Felicia", "Nikole", "Teressa", "Carole", "Tess", "Zofia", "Yolanda"
    };
    private static final String[] STATES = {
        "NY", "CA", "MS", "MD", "GA", "PA", "NJ", "WI", "IL", "MA", "CT", "SC", "NC", "VA", "TN", "FL"
    };

    private final JdbcTemplate template;
    private final PasswordHasher hasher;
    private final Random random;

    public DataSeeder(JdbcTemplate template, PasswordHasher hasher, Random random) {
        this.template = template;
        this.hasher = hasher;
        this.random = random;
    }

    public void ensureDefaultAdministrator() {
        boolean exists = template.queryForObject("select id from users where username = ?",
                rs -> rs.getLong(1), DEFAULT_ADMIN_USERNAME).isPresent();
        if (!exists) {
            template.update("insert into users (name, username, password, role) values (?, ?, ?, ?)",
                    "Admin User", DEFAULT_ADMIN_USERNAME, hasher.hash(DEFAULT_ADMIN_PASSWORD),
                    Role.ADMINISTRATOR.label());
        }
    }

    public void seedDemoDataIfEmpty() {
        String demoHash = hasher.hash(DEMO_PASSWORD);
        if (count("users") <= 1) {
            template.batchUpdate("insert into users (name, username, password, role) values (?, ?, ?, ?)",
                    demoUsers(demoHash));
        }
        if (count("customers") == 0) {
            template.batchUpdate("insert into customers (name, address, account_number, account_type, password) "
                    + "values (?, ?, ?, ?, ?)", demoCustomers(demoHash));
        }
    }

    private int count(String table) {
        return template.queryForObject("select count(*) from " + table, rs -> rs.getInt(1)).orElse(0);
    }

    private List<Object[]> demoUsers(String passwordHash) {
        List<Object[]> rows = new ArrayList<>();
        for (int i = 0; i < DEMO_USERS; i++) {
            String firstName = randomFirstName();
            String username = firstName.toLowerCase() + i;
            rows.add(new Object[] {fullName(firstName), username, passwordHash, Role.STANDARD.label()});
        }
        return rows;
    }

    private List<Object[]> demoCustomers(String passwordHash) {
        List<Object[]> rows = new ArrayList<>();
        for (int i = 0; i < DEMO_CUSTOMERS; i++) {
            String accountNumber = String.format("%06d-%03d", 100000 + i, random.nextInt(900) + 100);
            AccountType type = random.nextBoolean() ? AccountType.CURRENT : AccountType.SAVINGS;
            rows.add(new Object[] {fullName(randomFirstName()), randomAddress(), accountNumber, type.label(),
                passwordHash});
        }
        return rows;
    }

    private String randomFirstName() {
        String[] names = random.nextBoolean() ? MALE_NAMES : FEMALE_NAMES;
        return names[random.nextInt(names.length)];
    }

    private String fullName(String firstName) {
        return firstName + " " + MALE_NAMES[random.nextInt(MALE_NAMES.length)];
    }

    private String randomAddress() {
        return (random.nextInt(8066) + 1000) + " Example St, " + STATES[random.nextInt(STATES.length)]
                + " " + (random.nextInt(38208) + 1000);
    }
}
