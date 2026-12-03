package com.github.derickfelix.bankapplication.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcTemplate {

    private final ConnectionProvider connectionProvider;

    public JdbcTemplate(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    public int update(String sql, Object... params) {
        try (Connection c = connectionProvider.getConnection();
             PreparedStatement stmt = prepare(c, sql, params)) {
            return stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not execute: " + sql, e);
        }
    }

    public long insert(String sql, Object... params) {
        try (Connection c = connectionProvider.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(stmt, params);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("No generated key returned");
                }
                return keys.getLong(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not insert: " + sql, e);
        }
    }

    public void batchUpdate(String sql, List<Object[]> paramSets) {
        try (Connection c = connectionProvider.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            for (Object[] params : paramSets) {
                bind(stmt, params);
                stmt.addBatch();
            }
            stmt.executeBatch();
        } catch (SQLException e) {
            throw new DataAccessException("Could not execute batch: " + sql, e);
        }
    }

    public <T> List<T> queryForList(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection c = connectionProvider.getConnection();
             PreparedStatement stmt = prepare(c, sql, params);
             ResultSet rs = stmt.executeQuery()) {
            List<T> result = new ArrayList<>();
            while (rs.next()) {
                result.add(mapper.mapRow(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new DataAccessException("Could not query: " + sql, e);
        }
    }

    public <T> Optional<T> queryForObject(String sql, RowMapper<T> mapper, Object... params) {
        return queryForList(sql, mapper, params).stream().findFirst();
    }

    private static PreparedStatement prepare(Connection c, String sql, Object... params) throws SQLException {
        PreparedStatement stmt = c.prepareStatement(sql);
        bind(stmt, params);
        return stmt;
    }

    private static void bind(PreparedStatement stmt, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
    }
}
