package com.github.derickfelix.bankapplication.view;

import com.github.derickfelix.bankapplication.export.ExportFormat;
import com.github.derickfelix.bankapplication.export.TableData;
import com.github.derickfelix.bankapplication.export.TableExporter;
import com.github.derickfelix.bankapplication.service.ValidationException;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

public class ExportDialog {

    private final TableExporter exporter;
    private final List<ExportFormat> formats;

    public ExportDialog(TableExporter exporter, List<ExportFormat> formats) {
        this.exporter = exporter;
        this.formats = List.copyOf(formats);
    }

    public void show(TableData data) {
        List<CheckBox> columns = data.headers().stream().map(this::checked).toList();
        CheckBox selectAll = checked("Select all");
        selectAll.setOnAction(e -> columns.forEach(c -> c.setSelected(selectAll.isSelected())));
        ComboBox<ExportFormat> format = new ComboBox<>();
        format.getItems().setAll(formats);
        format.setValue(formats.get(0));
        format.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(ExportFormat f) {
                return f == null ? "" : f.displayName();
            }

            @Override
            public ExportFormat fromString(String s) {
                return null;
            }
        });

        VBox content = new VBox(6, new Label("Columns to export:"), selectAll);
        content.getChildren().addAll(columns);
        content.getChildren().addAll(new Label("Format:"), format);
        content.setPadding(new Insets(12));

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Export");
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.showAndWait()
                .filter(button -> button == ButtonType.OK)
                .ifPresent(button -> export(data, selectedIndexes(columns), format.getValue()));
    }

    private void export(TableData data, List<Integer> columns, ExportFormat format) {
        Dialogs.attempt(() -> {
            if (columns.isEmpty()) {
                throw new ValidationException("Please select at least one column.");
            }
            FileChooser chooser = new FileChooser();
            chooser.setInitialFileName("export." + format.extension());
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(format.displayName(),
                    "*." + format.extension()));
            File file = chooser.showSaveDialog(null);
            if (file != null) {
                exporter.export(data, columns, format, file.toPath());
                Dialogs.info("Data exported successfully!");
            }
        });
    }

    private CheckBox checked(String text) {
        CheckBox box = new CheckBox(text);
        box.setSelected(true);
        return box;
    }

    private static List<Integer> selectedIndexes(List<CheckBox> boxes) {
        List<Integer> selected = new ArrayList<>();
        IntStream.range(0, boxes.size()).filter(i -> boxes.get(i).isSelected()).forEach(selected::add);
        return selected;
    }
}
