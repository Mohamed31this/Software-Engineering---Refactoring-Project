package com.github.derickfelix.bankapplication.view;

import com.github.derickfelix.bankapplication.AppContext;
import com.github.derickfelix.bankapplication.model.Customer;
import com.github.derickfelix.bankapplication.model.User;
import com.github.derickfelix.bankapplication.security.Session;
import com.github.derickfelix.bankapplication.service.CustomerService;
import com.github.derickfelix.bankapplication.service.UserService;
import com.github.derickfelix.bankapplication.service.event.DataChanged;
import com.github.derickfelix.bankapplication.service.event.Observer;
import com.github.derickfelix.bankapplication.view.components.ColumnSpec;
import com.github.derickfelix.bankapplication.view.components.SearchTablePane;
import java.util.List;
import javafx.scene.control.Menu;

public class EmployeeHomeView extends HomeView {

    private final AppContext context;
    private final ExportDialog exportDialog;

    public EmployeeHomeView(AppContext context, Session session, Navigator navigator) {
        super(session, navigator);
        this.context = context;
        this.exportDialog = new ExportDialog(context.exporter(), context.exportFormats());
    }

    @Override
    protected List<Menu> createMenus() {
        Menu records = new Menu("Records");
        records.getItems().addAll(item("Users", this::openUsers), item("Customers", this::openCustomers));
        return List.of(records);
    }

    private void openUsers() {
        UserService users = context.userServiceFor(session());
        boolean admin = session().isAdministrator();
        UserFormDialog form = new UserFormDialog(users, admin);
        SearchTablePane<User> pane = new SearchTablePane<>(List.of(
                new ColumnSpec<User>("Id", u -> String.valueOf(u.getId())),
                new ColumnSpec<User>("Name", User::getName),
                new ColumnSpec<User>("Username", User::getUsername),
                new ColumnSpec<User>("Role", u -> u.getRole().label())), users::search)
                .withAdd(form::showForNew)
                .withExport(exportDialog::show);
        if (admin) {
            pane.withEdit(form::showFor).withDelete(user -> confirmAndRun(() -> users.delete(user)));
        }
        Observer<DataChanged<User>> refresh = event -> pane.refresh();
        users.changes().attach(refresh);
        openTab("Users", pane, () -> users.changes().detach(refresh));
    }

    private void openCustomers() {
        CustomerService customers = context.customerService();
        CustomerFormDialog form = new CustomerFormDialog(customers);
        SearchTablePane<Customer> pane = new SearchTablePane<>(List.of(
                new ColumnSpec<Customer>("Id", c -> String.valueOf(c.getId())),
                new ColumnSpec<Customer>("Name", Customer::getName),
                new ColumnSpec<Customer>("Address", Customer::getAddress),
                new ColumnSpec<Customer>("Account number", Customer::getAccountNumber),
                new ColumnSpec<Customer>("Account type", c -> c.getAccountType().label())), customers::search)
                .withAdd(form::showForNew)
                .withEdit(form::showFor)
                .withDelete(customer -> confirmAndRun(() -> customers.delete(customer)))
                .withExport(exportDialog::show);
        Observer<DataChanged<Customer>> refresh = event -> pane.refresh();
        customers.changes().attach(refresh);
        openTab("Customers", pane, () -> customers.changes().detach(refresh));
    }

    private static void confirmAndRun(Runnable deletion) {
        if (Dialogs.confirm("Are you sure you want to delete it?")) {
            if (Dialogs.attempt(deletion)) {
                Dialogs.info("Deleted successfully!");
            }
        }
    }
}
