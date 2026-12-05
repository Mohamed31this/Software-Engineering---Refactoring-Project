package com.github.derickfelix.bankapplication.view;

import com.github.derickfelix.bankapplication.model.Operation;
import com.github.derickfelix.bankapplication.service.AccountService;
import com.github.derickfelix.bankapplication.service.event.Observer;
import com.github.derickfelix.bankapplication.view.components.ColumnSpec;
import com.github.derickfelix.bankapplication.view.components.SearchTablePane;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

public class HistoryPane extends BorderPane {

    private final AccountService accounts;
    private final String accountNumber;
    private final Label balance = new Label();
    private final SearchTablePane<Operation> table;
    private final Observer<Operation> refresher = operation -> refresh();

    public HistoryPane(AccountService accounts, String accountNumber, ExportDialog exportDialog) {
        this.accounts = accounts;
        this.accountNumber = accountNumber;
        this.table = new SearchTablePane<>(List.of(
                new ColumnSpec<Operation>("Date", op -> Formats.dateTime(op.getCreatedAt())),
                new ColumnSpec<Operation>("Amount", op -> Formats.money(op.signedAmount())),
                new ColumnSpec<Operation>("Type", op -> op.getType().label()),
                new ColumnSpec<Operation>("Account", Operation::getAccountNumber)),
                term -> accounts.historyOf(accountNumber))
                .withoutSearchField()
                .withExport(exportDialog::show);
        balance.getStyleClass().add("balance");
        HBox header = new HBox(8, new Label("Current balance:"), balance);
        header.setPadding(new Insets(8));
        setTop(header);
        setCenter(table);
        refresh();
        accounts.operationEvents().attach(refresher);
    }

    public void dispose() {
        accounts.operationEvents().detach(refresher);
    }

    private void refresh() {
        balance.setText(Formats.money(accounts.balanceOf(accountNumber)));
        table.refresh();
    }
}
