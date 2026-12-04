package com.github.derickfelix.bankapplication.repository.jdbc;

import com.github.derickfelix.bankapplication.database.JdbcTemplate;
import com.github.derickfelix.bankapplication.database.RowMapper;
import com.github.derickfelix.bankapplication.model.Role;
import com.github.derickfelix.bankapplication.model.User;
import com.github.derickfelix.bankapplication.repository.UserRepository;
import java.util.List;
import java.util.Optional;

class JdbcUserRepository implements UserRepository {

    private static final RowMapper<User> MAPPER = rs -> User.builder()
            .id(rs.getLong("id"))
            .name(rs.getString("name"))
            .username(rs.getString("username"))
            .passwordHash(rs.getString("password"))
            .role(Role.fromLabel(rs.getString("role")))
            .build();

    private final JdbcTemplate template;

    JdbcUserRepository(JdbcTemplate template) {
        this.template = template;
    }

    @Override
    public List<User> findAll() {
        return template.queryForList("select * from users order by id", MAPPER);
    }

    @Override
    public Optional<User> findById(Long id) {
        return template.queryForObject("select * from users where id = ?", MAPPER, id);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return template.queryForObject("select * from users where username = ?", MAPPER, username);
    }

    @Override
    public List<User> search(String term) {
        String like = SearchTerm.likePattern(term);
        return template.queryForList("select * from users where id = ? or upper(name) like ? "
                + "or upper(username) like ? or upper(role) like ? order by id",
                MAPPER, SearchTerm.idOrNone(term), like, like, like);
    }

    @Override
    public User save(User user) {
        if (user.isNew()) {
            long id = template.insert("insert into users (name, username, password, role) values (?, ?, ?, ?)",
                    user.getName(), user.getUsername(), user.getPasswordHash(), user.getRole().label());
            return user.toBuilder().id(id).build();
        }
        template.update("update users set name = ?, username = ?, role = ? where id = ?",
                user.getName(), user.getUsername(), user.getRole().label(), user.getId());
        return user;
    }

    @Override
    public void updatePassword(Long id, String passwordHash) {
        template.update("update users set password = ? where id = ?", passwordHash, id);
    }

    @Override
    public boolean deleteById(Long id) {
        return template.update("delete from users where id = ?", id) > 0;
    }
}
