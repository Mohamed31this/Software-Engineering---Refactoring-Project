package com.github.derickfelix.bankapplication.view;

import com.github.derickfelix.bankapplication.service.BusinessException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;

public final class Dialogs {

    public static final String TITLE = "Zwei Bank Application";

    private Dialogs() {
    }

    public static void info(String message) {
        show(Alert.AlertType.INFORMATION, message);
    }

    public static void warning(String message) {
        show(Alert.AlertType.WARNING, message);
    }

    public static boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setTitle(TITLE);
        alert.setHeaderText(null);
        Optional<ButtonType> answer = alert.showAndWait();
        return answer.isPresent() && answer.get() == ButtonType.YES;
    }

    public static void error(String message, Throwable error) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setTitle(TITLE);
        alert.setHeaderText(null);
        TextArea details = new TextArea(stackTrace(error));
        details.setEditable(false);
        alert.getDialogPane().setExpandableContent(details);
        alert.showAndWait();
    }

    public static boolean attempt(Runnable action) {
        try {
            action.run();
            return true;
        } catch (BusinessException e) {
            warning(e.getMessage());
        } catch (RuntimeException e) {
            error("Unexpected error: " + e.getMessage(), e);
        }
        return false;
    }

    private static void show(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message);
        alert.setTitle(TITLE);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private static String stackTrace(Throwable error) {
        StringWriter writer = new StringWriter();
        error.printStackTrace(new PrintWriter(writer));
        return writer.toString();
    }
}
