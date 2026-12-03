package com.github.derickfelix.bankapplication.database;

import java.nio.file.Path;

public final class AppConfig {

    private static AppConfig instance;

    private final String databaseUrl;
    private final String databaseUser;
    private final String databasePassword;
    private final boolean seedDemoData;

    private AppConfig() {
        String defaultUrl = "jdbc:h2:" + Path.of(System.getProperty("user.home"), ".zweibank", "db");
        this.databaseUrl = System.getProperty("bank.db.url", defaultUrl);
        this.databaseUser = System.getProperty("bank.db.user", "sa");
        this.databasePassword = System.getProperty("bank.db.password", "");
        this.seedDemoData = Boolean.parseBoolean(System.getProperty("bank.seed", "true"));
    }

    public static synchronized AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    public String databaseUrl() {
        return databaseUrl;
    }

    public String databaseUser() {
        return databaseUser;
    }

    public String databasePassword() {
        return databasePassword;
    }

    public boolean seedDemoData() {
        return seedDemoData;
    }
}
