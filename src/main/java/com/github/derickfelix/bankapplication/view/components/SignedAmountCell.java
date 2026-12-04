package com.github.derickfelix.bankapplication.view.components;

import javafx.scene.control.TableCell;

public class SignedAmountCell<T> extends TableCell<T, String> {

    private static final String NEGATIVE = "negative";

    @Override
    protected void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        getStyleClass().remove(NEGATIVE);
        setText(empty ? null : item);
        if (!empty && item != null && item.matches("-\\d.*")) {
            getStyleClass().add(NEGATIVE);
        }
    }
}
