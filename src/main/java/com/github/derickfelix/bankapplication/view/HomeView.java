package com.github.derickfelix.bankapplication.view;

import com.github.derickfelix.bankapplication.security.Session;
import java.time.LocalDate;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

public abstract class HomeView {

    private final Session session;
    private final Navigator navigator;
    private final TabPane tabs = new TabPane();

    protected HomeView(Session session, Navigator navigator) {
        this.session = session;
        this.navigator = navigator;
    }

    public final Parent build() {
        Menu file = new Menu("File");
        file.getItems().addAll(item("Logout", navigator::logout), item("Exit", navigator::exit));
        Menu help = new Menu("Help");
        help.getItems().add(item("About", AboutDialog::show));

        MenuBar menuBar = new MenuBar(file);
        menuBar.getMenus().addAll(createMenus());
        menuBar.getMenus().add(help);

        BorderPane root = new BorderPane();
        root.setTop(menuBar);
        root.setCenter(new StackPane(background(), tabs));
        root.setBottom(statusBar());
        return root;
    }

    protected abstract List<Menu> createMenus();

    protected Session session() {
        return session;
    }

    protected void openTab(String title, Node content, Runnable onClose) {
        for (Tab existing : tabs.getTabs()) {
            if (existing.getText().equals(title)) {
                tabs.getSelectionModel().select(existing);
                return;
            }
        }
        Tab tab = new Tab(title, content);
        tab.setOnClosed(e -> onClose.run());
        tabs.getTabs().add(tab);
        tabs.getSelectionModel().select(tab);
    }

    protected static MenuItem item(String text, Runnable action) {
        MenuItem item = new MenuItem(text);
        item.setOnAction(e -> action.run());
        return item;
    }

    private Node background() {
        ImageView image = new ImageView(new Image(HomeView.class.getResourceAsStream("/images/desktop-background.png")));
        image.setPreserveRatio(true);
        image.setOpacity(0.35);
        return image;
    }

    private Node statusBar() {
        Label user = new Label(session.displayName().toUpperCase());
        Label date = new Label(Formats.date(LocalDate.now()));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox bar = new HBox(8, user, spacer, date);
        bar.setPadding(new Insets(4, 8, 4, 8));
        bar.getStyleClass().add("status-bar");
        return bar;
    }
}
