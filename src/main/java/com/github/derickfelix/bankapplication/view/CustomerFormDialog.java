package com.github.derickfelix.bankapplication.view;

import com.github.derickfelix.bankapplication.model.AccountType;
import com.github.derickfelix.bankapplication.model.Customer;
import com.github.derickfelix.bankapplication.service.CustomerForm;
import com.github.derickfelix.bankapplication.service.CustomerService;
import com.github.derickfelix.bankapplication.view.components.FormDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class CustomerFormDialog {

    private final CustomerService service;

    public CustomerFormDialog(CustomerService service) {
        this.service = service;
    }

    public void showForNew() {
        show(null);
    }

    public void showFor(Customer customer) {
        show(customer);
    }

    private void show(Customer customer) {
        boolean isNew = customer == null;
        TextField name = new TextField(isNew ? "" : customer.getName());
        TextField address = new TextField(isNew ? "" : customer.getAddress());
        TextField accountNumber = new TextField(isNew ? "" : customer.getAccountNumber());
        ComboBox<AccountType> type = new ComboBox<>();
        type.getItems().setAll(AccountType.values());
        type.setValue(isNew ? null : customer.getAccountType());
        PasswordField password = new PasswordField();

        FormDialog form = new FormDialog(isNew ? "New customer" : "Edit customer")
                .field("Name:", name)
                .field("Address:", address)
                .field("Account number:", accountNumber)
                .field("Account type:", type);
        if (isNew) {
            form.field("Password:", password);
        }
        Long id = isNew ? null : customer.getId();
        form.showAndSave(() -> {
            service.save(new CustomerForm(id, name.getText(), address.getText(), accountNumber.getText(),
                    type.getValue(), password.getText()));
            Dialogs.info("Content saved successfully!");
        });
    }
}
