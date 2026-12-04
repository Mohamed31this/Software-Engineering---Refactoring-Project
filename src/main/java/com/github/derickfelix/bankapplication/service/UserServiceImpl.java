package com.github.derickfelix.bankapplication.service;

import com.github.derickfelix.bankapplication.model.User;
import com.github.derickfelix.bankapplication.repository.UserRepository;
import com.github.derickfelix.bankapplication.security.PasswordHasher;
import com.github.derickfelix.bankapplication.service.event.DataChanged;
import com.github.derickfelix.bankapplication.service.event.EventSubject;
import com.github.derickfelix.bankapplication.service.event.Subject;
import java.util.List;

public class UserServiceImpl implements UserService {

    private final UserRepository users;
    private final PasswordHasher hasher;
    private final EventSubject<DataChanged<User>> events = new EventSubject<>();

    public UserServiceImpl(UserRepository users, PasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    @Override
    public List<User> search(String term) {
        return List.copyOf(users.search(term));
    }

    @Override
    public User save(UserForm form) {
        User user = toUser(form);
        ensureUsernameIsFree(user);
        User saved = users.save(user);
        events.notifyObservers(new DataChanged<>(DataChanged.Kind.SAVED, saved));
        return saved;
    }

    @Override
    public void delete(User user) {
        if (users.deleteById(user.getId())) {
            events.notifyObservers(new DataChanged<>(DataChanged.Kind.DELETED, user));
        }
    }

    @Override
    public Subject<DataChanged<User>> changes() {
        return events;
    }

    private User toUser(UserForm form) {
        User.Builder builder = User.builder()
                .id(form.id())
                .name(Validation.requireText(form.name(), "Name"))
                .username(Validation.requireText(form.username(), "Username"))
                .role(Validation.requireValue(form.role(), "Role"));
        if (form.isNew()) {
            builder.passwordHash(hasher.hash(Validation.requireText(form.password(), "Password")));
        }
        return builder.build();
    }

    private void ensureUsernameIsFree(User user) {
        users.findByUsername(user.getUsername())
                .filter(existing -> !existing.getId().equals(user.getId()))
                .ifPresent(existing -> {
                    throw new ValidationException("Username " + user.getUsername() + " is already in use!");
                });
    }
}
