package com.github.derickfelix.bankapplication.view;

import java.time.LocalDate;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public final class AboutDialog {

    private AboutDialog() {
    }

    public static void show() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Zwei Bank Application 2.0 (JavaFX)");
        ImageView logo = new ImageView(new Image(AboutDialog.class.getResourceAsStream("/images/logo.png")));
        logo.setFitHeight(48);
        logo.setPreserveRatio(true);
        alert.setGraphic(logo);
        alert.setContentText("Deposits, withdraws, customers and users management.\n"
                + "Original author: Derick Felix (MIT License).\n"
                + "Date: " + Formats.date(LocalDate.now()));
        alert.showAndWait();
    }
}
