package com.github.derickfelix.bankapplication.view;

import com.github.derickfelix.bankapplication.model.Operation;
import com.github.derickfelix.bankapplication.model.OperationType;
import com.github.derickfelix.bankapplication.service.AccountService;
import com.github.derickfelix.bankapplication.service.event.Observer;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

public class TransactionPane extends GridPane {

    private final AccountService accounts;
    private final OperationType type;
    private final String accountNumber;
    private final Label balance = new Label();
    private final TextField amount = new TextField();
    private final PasswordField password = new PasswordField();
    private final Observer<Operation> balanceObserver = operation -> refreshBalance();

    public TransactionPane(AccountService accounts, OperationType type, String accountNumber) {
        this.accounts = accounts;
        this.type = type;
        this.accountNumber = accountNumber;
        buildForm();
        refreshBalance();
        accounts.operationEvents().attach(balanceObserver);
    }

    public void dispose() {
        accounts.operationEvents().detach(balanceObserver);
    }

    private void buildForm() {
        setHgap(10);
        setVgap(10);
        setPadding(new Insets(20));
        balance.getStyleClass().add("balance");
        amount.setPromptText("0.00");
        Button confirm = new Button(type.label());
        confirm.setDefaultButton(true);
        confirm.setOnAction(e -> perform());
        addRow(0, new Label("Account:"), new Label(accountNumber));
        addRow(1, new Label("Current balance:"), balance);
        addRow(2, new Label(type.label() + " amount:"), amount);
        addRow(3, new Label("Password:"), password);
        add(confirm, 1, 4);
    }

    private void perform() {
        boolean done = Dialogs.attempt(() -> accounts.perform(type, accountNumber, amount.getText(),
                password.getText()));
        password.clear();
        if (done) {
            amount.clear();
            Dialogs.info(type.label() + " performed successfully!");
        }
    }

    private void refreshBalance() {
        balance.setText(Formats.money(accounts.balanceOf(accountNumber)));
    }
}
