package com.github.derickfelix.bankapplication.repository.jdbc;

import com.github.derickfelix.bankapplication.database.JdbcTemplate;
import com.github.derickfelix.bankapplication.database.RowMapper;
import com.github.derickfelix.bankapplication.model.Operation;
import com.github.derickfelix.bankapplication.model.OperationType;
import com.github.derickfelix.bankapplication.repository.OperationRepository;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

class JdbcOperationRepository implements OperationRepository {

    private static final String HISTORY_SQL = """
            select created_at, account_number, amount, 'DEPOSIT' as type from deposits where account_number = ?
            union all
            select created_at, account_number, amount, 'WITHDRAW' as type from withdraws where account_number = ?
            order by created_at
            """;

    private static final String BALANCE_SQL = """
            select coalesce((select sum(amount) from deposits where account_number = ?), 0)
                 - coalesce((select sum(amount) from withdraws where account_number = ?), 0)
            """;

    private static final RowMapper<Operation> MAPPER = rs -> new Operation(
            rs.getTimestamp("created_at").toLocalDateTime(),
            rs.getString("account_number"),
            rs.getBigDecimal("amount"),
            OperationType.valueOf(rs.getString("type")));

    private final JdbcTemplate template;

    JdbcOperationRepository(JdbcTemplate template) {
        this.template = template;
    }

    @Override
    public void save(Operation operation) {
        String table = operation.getType() == OperationType.DEPOSIT ? "deposits" : "withdraws";
        template.update("insert into " + table + " (created_at, account_number, amount) values (?, ?, ?)",
                Timestamp.valueOf(operation.getCreatedAt()), operation.getAccountNumber(), operation.getAmount());
    }

    @Override
    public List<Operation> findByAccountNumber(String accountNumber) {
        return template.queryForList(HISTORY_SQL, MAPPER, accountNumber, accountNumber);
    }

    @Override
    public BigDecimal balanceOf(String accountNumber) {
        return template.queryForObject(BALANCE_SQL, rs -> rs.getBigDecimal(1), accountNumber, accountNumber)
                .orElse(BigDecimal.ZERO);
    }
}
