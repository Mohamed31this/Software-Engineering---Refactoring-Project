package com.github.derickfelix.bankapplication.service;

import com.github.derickfelix.bankapplication.model.Role;
import com.github.derickfelix.bankapplication.model.User;
import com.github.derickfelix.bankapplication.security.Session;
import com.github.derickfelix.bankapplication.service.event.DataChanged;
import com.github.derickfelix.bankapplication.service.event.Subject;
import java.util.List;

public class SecuredUserService implements UserService {

    private final UserService target;
    private final Session session;

    public SecuredUserService(UserService target, Session session) {
        this.target = target;
        this.session = session;
    }

    @Override
    public List<User> search(String term) {
        return target.search(term);
    }

    @Override
    public User save(UserForm form) {
        boolean needsAdmin = !form.isNew() || form.role() == Role.ADMINISTRATOR;
        if (needsAdmin && !session.isAdministrator()) {
            throw new AccessDeniedException("You do not have permission for this operation!");
        }
        return target.save(form);
    }

    @Override
    public void delete(User user) {
        if (!session.isAdministrator()) {
            throw new AccessDeniedException("You do not have permission for this operation!");
        }
        boolean deletingSelf = session.user().map(me -> me.equals(user)).orElse(false);
        if (deletingSelf) {
            throw new AccessDeniedException("You cannot delete your own account.");
        }
        target.delete(user);
    }

    @Override
    public Subject<DataChanged<User>> changes() {
        return target.changes();
    }
}
