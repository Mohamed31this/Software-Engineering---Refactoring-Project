package com.github.derickfelix.bankapplication.view.components;

import com.github.derickfelix.bankapplication.view.Dialogs;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

public class FormDialog {

    private final Dialog<ButtonType> dialog = new Dialog<>();
    private final GridPane grid = new GridPane();
    private int rows;

    public FormDialog(String title) {
        dialog.setTitle(title);
        dialog.setHeaderText(title);
        grid.setHgap(8);
        grid.setVgap(8);
        grid.setPadding(new Insets(12));
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CLOSE);
        ((Button) dialog.getDialogPane().lookupButton(ButtonType.OK)).setText("Save");
    }

    public FormDialog field(String label, Node input) {
        grid.addRow(rows++, new Label(label), input);
        return this;
    }

    public void showAndSave(Runnable save) {
        Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            if (!Dialogs.attempt(save)) {
                event.consume();
            }
        });
        dialog.showAndWait();
    }
}
