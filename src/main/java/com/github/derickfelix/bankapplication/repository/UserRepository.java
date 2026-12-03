package com.github.derickfelix.bankapplication.repository;

import com.github.derickfelix.bankapplication.model.User;
import java.util.Optional;

public interface UserRepository extends Repository<User, Long>, Searchable<User> {

    Optional<User> findByUsername(String username);

    void updatePassword(Long id, String passwordHash);
}
