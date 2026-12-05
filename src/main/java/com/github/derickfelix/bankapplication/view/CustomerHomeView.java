package com.github.derickfelix.bankapplication.view;

import com.github.derickfelix.bankapplication.AppContext;
import com.github.derickfelix.bankapplication.model.OperationType;
import com.github.derickfelix.bankapplication.security.Session;
import java.util.List;
import javafx.scene.control.Menu;

public class CustomerHomeView extends HomeView {

    private final AppContext context;
    private final String accountNumber;

    public CustomerHomeView(AppContext context, Session session, Navigator navigator) {
        super(session, navigator);
        this.context = context;
        this.accountNumber = session.customer()
                .orElseThrow(() -> new IllegalStateException("Customer not authenticated!"))
                .getAccountNumber();
    }

    @Override
    protected List<Menu> createMenus() {
        Menu operations = new Menu("Operations");
        operations.getItems().addAll(
                item("Deposit", () -> openTransaction(OperationType.DEPOSIT)),
                item("Withdraw", () -> openTransaction(OperationType.WITHDRAW)),
                item("Account history", this::openHistory));
        return List.of(operations);
    }

    private void openTransaction(OperationType type) {
        TransactionPane pane = new TransactionPane(context.accountService(), type, accountNumber);
        openTab(type.label(), pane, pane::dispose);
    }

    private void openHistory() {
        ExportDialog export = new ExportDialog(context.exporter(), context.exportFormats());
        HistoryPane pane = new HistoryPane(context.accountService(), accountNumber, export);
        openTab("Account history", pane, pane::dispose);
    }
}
