package com.github.derickfelix.bankapplication.model;

public final class User extends Entity {

    private final String username;
    private final String passwordHash;
    private final Role role;

    private User(Builder builder) {
        super(builder.id, builder.name);
        this.username = builder.username;
        this.passwordHash = builder.passwordHash;
        this.role = builder.role;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Builder toBuilder() {
        return new Builder().id(getId()).name(getName()).username(username)
                .passwordHash(passwordHash).role(role);
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public boolean isAdministrator() {
        return role == Role.ADMINISTRATOR;
    }

    public static final class Builder {
        private Long id;
        private String name;
        private String username;
        private String passwordHash;
        private Role role = Role.STANDARD;

        private Builder() {
        }

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public Builder passwordHash(String passwordHash) {
            this.passwordHash = passwordHash;
            return this;
        }

        public Builder role(Role role) {
            this.role = role;
            return this;
        }

        public User build() {
            requireText(name, "name");
            requireText(username, "username");
            if (role == null) {
                throw new IllegalStateException("role is required");
            }
            return new User(this);
        }
    }
}
