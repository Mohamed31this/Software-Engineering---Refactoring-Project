package com.github.derickfelix.bankapplication.service;

import com.github.derickfelix.bankapplication.model.Role;

public record UserForm(Long id, String name, String username, Role role, String password) {

    public boolean isNew() {
        return id == null;
    }
}
