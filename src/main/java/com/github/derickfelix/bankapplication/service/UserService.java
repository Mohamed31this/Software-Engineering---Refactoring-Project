package com.github.derickfelix.bankapplication.service;

import com.github.derickfelix.bankapplication.model.User;
import com.github.derickfelix.bankapplication.service.event.DataChanged;
import com.github.derickfelix.bankapplication.service.event.Subject;
import java.util.List;

public interface UserService {

    List<User> search(String term);

    User save(UserForm form);

    void delete(User user);

    Subject<DataChanged<User>> changes();
}
