package com.github.derickfelix.bankapplication;

import com.github.derickfelix.bankapplication.view.Dialogs;
import com.github.derickfelix.bankapplication.view.Navigator;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

public class BankApplication extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            AppContext context = AppContext.createDefault();
            new Navigator(primaryStage, context).showLogin();
        } catch (RuntimeException e) {
            Dialogs.error("The application could not start (is another instance already running?).", e);
            Platform.exit();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
