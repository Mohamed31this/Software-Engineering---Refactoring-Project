package com.github.derickfelix.bankapplication.view;

import com.github.derickfelix.bankapplication.model.Role;
import com.github.derickfelix.bankapplication.model.User;
import com.github.derickfelix.bankapplication.service.UserForm;
import com.github.derickfelix.bankapplication.service.UserService;
import com.github.derickfelix.bankapplication.view.components.FormDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class UserFormDialog {

    private final UserService service;
    private final boolean canGrantAdministrator;

    public UserFormDialog(UserService service, boolean canGrantAdministrator) {
        this.service = service;
        this.canGrantAdministrator = canGrantAdministrator;
    }

    public void showForNew() {
        show(null);
    }

    public void showFor(User user) {
        show(user);
    }

    private void show(User user) {
        boolean isNew = user == null;
        TextField name = new TextField(isNew ? "" : user.getName());
        TextField username = new TextField(isNew ? "" : user.getUsername());
        ComboBox<Role> role = new ComboBox<>();
        role.getItems().add(Role.STANDARD);
        if (canGrantAdministrator) {
            role.getItems().add(Role.ADMINISTRATOR);
        }
        role.setValue(isNew ? Role.STANDARD : user.getRole());
        PasswordField password = new PasswordField();

        FormDialog form = new FormDialog(isNew ? "New user" : "Edit user")
                .field("Name:", name)
                .field("Username:", username)
                .field("Role:", role);
        if (isNew) {
            form.field("Password:", password);
        }
        Long id = isNew ? null : user.getId();
        form.showAndSave(() -> {
            service.save(new UserForm(id, name.getText(), username.getText(), role.getValue(), password.getText()));
            Dialogs.info("Content saved successfully!");
        });
    }
}
