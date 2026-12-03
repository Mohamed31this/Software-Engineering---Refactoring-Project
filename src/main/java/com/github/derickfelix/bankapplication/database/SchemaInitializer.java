package com.github.derickfelix.bankapplication.database;

public class SchemaInitializer {

    private static final String[] TABLES = {
        """
        create table if not exists customers (
            id identity primary key, name varchar(255), address varchar(255),
            account_number varchar(64) unique, account_type varchar(32), password varchar(128))
        """,
        """
        create table if not exists users (
            id identity primary key, name varchar(255), username varchar(64) unique,
            password varchar(128), role varchar(32))
        """,
        """
        create table if not exists deposits (
            id identity primary key, created_at timestamp, account_number varchar(64), amount decimal(19, 2))
        """,
        """
        create table if not exists withdraws (
            id identity primary key, created_at timestamp, account_number varchar(64), amount decimal(19, 2))
        """
    };

    private final JdbcTemplate template;

    public SchemaInitializer(JdbcTemplate template) {
        this.template = template;
    }

    public void createTables() {
        for (String ddl : TABLES) {
            template.update(ddl);
        }
    }
}
