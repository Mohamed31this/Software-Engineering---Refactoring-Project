package com.github.derickfelix.bankapplication.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class H2ConnectionProvider implements ConnectionProvider {

    private final String url;
    private final String user;
    private final String password;

    public H2ConnectionProvider(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public static H2ConnectionProvider fromConfig(AppConfig config) {
        return new H2ConnectionProvider(config.databaseUrl(), config.databaseUser(), config.databasePassword());
    }

    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
