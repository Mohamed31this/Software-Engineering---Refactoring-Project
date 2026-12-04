package com.github.derickfelix.bankapplication.repository.jdbc;

import com.github.derickfelix.bankapplication.database.JdbcTemplate;
import com.github.derickfelix.bankapplication.database.RowMapper;
import com.github.derickfelix.bankapplication.model.AccountType;
import com.github.derickfelix.bankapplication.model.Customer;
import com.github.derickfelix.bankapplication.repository.CustomerRepository;
import java.util.List;
import java.util.Optional;

class JdbcCustomerRepository implements CustomerRepository {

    private static final RowMapper<Customer> MAPPER = rs -> Customer.builder()
            .id(rs.getLong("id"))
            .name(rs.getString("name"))
            .address(rs.getString("address"))
            .accountNumber(rs.getString("account_number"))
            .accountType(AccountType.fromLabel(rs.getString("account_type")))
            .passwordHash(rs.getString("password"))
            .build();

    private final JdbcTemplate template;

    JdbcCustomerRepository(JdbcTemplate template) {
        this.template = template;
    }

    @Override
    public List<Customer> findAll() {
        return template.queryForList("select * from customers order by id", MAPPER);
    }

    @Override
    public Optional<Customer> findById(Long id) {
        return template.queryForObject("select * from customers where id = ?", MAPPER, id);
    }

    @Override
    public Optional<Customer> findByAccountNumber(String accountNumber) {
        return template.queryForObject("select * from customers where account_number = ?", MAPPER, accountNumber);
    }

    @Override
    public List<Customer> search(String term) {
        String like = SearchTerm.likePattern(term);
        return template.queryForList("select * from customers where id = ? or upper(name) like ? "
                + "or upper(address) like ? or upper(account_number) like ? or upper(account_type) like ? "
                + "order by id", MAPPER, SearchTerm.idOrNone(term), like, like, like, like);
    }

    @Override
    public Customer save(Customer customer) {
        if (customer.isNew()) {
            long id = template.insert("insert into customers (name, address, account_number, account_type, password) "
                    + "values (?, ?, ?, ?, ?)", customer.getName(), customer.getAddress(),
                    customer.getAccountNumber(), customer.getAccountType().label(), customer.getPasswordHash());
            return customer.toBuilder().id(id).build();
        }
        template.update("update customers set name = ?, address = ?, account_number = ?, account_type = ? "
                + "where id = ?", customer.getName(), customer.getAddress(), customer.getAccountNumber(),
                customer.getAccountType().label(), customer.getId());
        return customer;
    }

    @Override
    public boolean deleteById(Long id) {
        return template.update("delete from customers where id = ?", id) > 0;
    }
}
