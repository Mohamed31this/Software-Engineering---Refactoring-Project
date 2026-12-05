package com.github.derickfelix.bankapplication.view;

import com.github.derickfelix.bankapplication.AppContext;
import com.github.derickfelix.bankapplication.security.Session;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class Navigator {

    private static final String STYLESHEET = "/styles/bank.css";

    private final Stage stage;
    private final AppContext context;

    public Navigator(Stage stage, AppContext context) {
        this.stage = stage;
        this.context = context;
        stage.getIcons().add(new Image(Navigator.class.getResourceAsStream("/images/logo.png")));
        stage.setTitle(Dialogs.TITLE);
        stage.setOnCloseRequest(event -> {
            event.consume();
            exit();
        });
    }

    public void showLogin() {
        show(new LoginView(context.authenticationService(), this::showHome).build(), false);
        stage.setMaximized(false);
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    public void showHome(Session session) {
        Parent root = session.isEmployee()
                ? new EmployeeHomeView(context, session, this).build()
                : new CustomerHomeView(context, session, this).build();
        show(root, true);
        stage.setMaximized(true);
    }

    public void logout() {
        showLogin();
    }

    public void exit() {
        if (Dialogs.confirm("Are you sure you want to exit?")) {
            Platform.exit();
        }
    }

    private void show(Parent root, boolean resizable) {
        Scene scene = new Scene(root);
        scene.getStylesheets().add(Navigator.class.getResource(STYLESHEET).toExternalForm());
        stage.setScene(scene);
        stage.setResizable(resizable);
        stage.show();
    }
}
