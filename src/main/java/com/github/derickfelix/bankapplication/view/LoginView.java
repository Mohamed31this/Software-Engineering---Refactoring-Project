package com.github.derickfelix.bankapplication.view;

import com.github.derickfelix.bankapplication.security.Session;
import com.github.derickfelix.bankapplication.service.AuthenticationService;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class LoginView {

    private final AuthenticationService authentication;
    private final Consumer<Session> onSuccess;
    private final TextField identifier = new TextField();
    private final PasswordField password = new PasswordField();

    public LoginView(AuthenticationService authentication, Consumer<Session> onSuccess) {
        this.authentication = authentication;
        this.onSuccess = onSuccess;
    }

    public Parent build() {
        ImageView logo = new ImageView(new Image(LoginView.class.getResourceAsStream("/images/logo.png")));
        logo.setFitHeight(72);
        logo.setPreserveRatio(true);
        Label title = new Label("Zwei Bank");
        title.getStyleClass().add("title");

        identifier.setPromptText("Username or account number");
        identifier.setPrefColumnCount(20);
        password.setPromptText("Password");
        password.setOnAction(e -> login());

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.addRow(0, new Label("User / Account:"), identifier);
        form.addRow(1, new Label("Password:"), password);

        Button login = new Button("Login");
        login.setDefaultButton(true);
        login.setOnAction(e -> login());
        Button exit = new Button("Exit");
        exit.setCancelButton(true);
        exit.setOnAction(e -> Platform.exit());
        HBox buttons = new HBox(8, login, exit);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox root = new VBox(14, logo, title, form, buttons);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(24));
        root.getStyleClass().add("login");
        return root;
    }

    private void login() {
        Dialogs.attempt(() -> onSuccess.accept(authentication.login(identifier.getText(), password.getText())));
        password.clear();
    }
}
