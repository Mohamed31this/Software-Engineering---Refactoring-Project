package com.github.derickfelix.bankapplication.view.components;

import com.github.derickfelix.bankapplication.export.TableData;
import com.github.derickfelix.bankapplication.view.Dialogs;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.BorderPane;

public class SearchTablePane<T> extends BorderPane {

    private final TableView<T> table = new TableView<>();
    private final TextField searchField = new TextField();
    private final Button searchButton = new Button("Search");
    private final Label status = new Label();
    private final Button editButton = new Button("Edit");
    private final Button deleteButton = new Button("Delete");
    private final Button exportButton = new Button("Export");
    private final List<ColumnSpec<T>> columns;
    private final Function<String, List<T>> searchFunction;
    private Consumer<T> onEdit;
    private Consumer<T> onDelete;
    private Consumer<TableData> onExport;

    public SearchTablePane(List<ColumnSpec<T>> columns, Function<String, List<T>> searchFunction) {
        this.columns = List.copyOf(columns);
        this.searchFunction = searchFunction;
        columns.forEach(spec -> table.getColumns().add(column(spec)));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("Type a term and press Search (empty = everything)."));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, item) -> updateState());
        table.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && onEdit != null && !editButton.isDisabled()) {
                onEdit.accept(selected());
            }
        });
        setCenter(table);
        setBottom(status);
        BorderPane.setMargin(status, new Insets(4, 8, 4, 8));
        setTop(createToolBar());
        updateState();
    }

    public SearchTablePane<T> withAdd(Runnable onAdd) {
        Button add = new Button("Add");
        add.setOnAction(e -> onAdd.run());
        ((ToolBar) getTop()).getItems().add(2, add);
        return this;
    }

    public SearchTablePane<T> withEdit(Consumer<T> action) {
        this.onEdit = action;
        editButton.setVisible(true);
        editButton.setManaged(true);
        return this;
    }

    public SearchTablePane<T> withDelete(Consumer<T> action) {
        this.onDelete = action;
        deleteButton.setVisible(true);
        deleteButton.setManaged(true);
        return this;
    }

    public SearchTablePane<T> withExport(Consumer<TableData> action) {
        this.onExport = action;
        exportButton.setVisible(true);
        exportButton.setManaged(true);
        return this;
    }

    public SearchTablePane<T> withoutSearchField() {
        searchField.setVisible(false);
        searchField.setManaged(false);
        searchButton.setText("Refresh");
        return this;
    }

    public TableView<T> table() {
        return table;
    }

    public void refresh() {
        Dialogs.attempt(() -> {
            table.setItems(FXCollections.observableArrayList(searchFunction.apply(searchField.getText())));
            updateState();
        });
    }

    public TableData currentData() {
        List<String> headers = columns.stream().map(ColumnSpec::title).toList();
        List<List<String>> rows = table.getItems().stream()
                .map(item -> columns.stream().map(spec -> nullSafe(spec.value().apply(item))).toList())
                .toList();
        return new TableData(headers, rows);
    }

    private ToolBar createToolBar() {
        searchField.setPromptText("Search...");
        searchField.setOnAction(e -> refresh());
        searchButton.setOnAction(e -> refresh());
        editButton.setOnAction(e -> onEdit.accept(selected()));
        deleteButton.setOnAction(e -> onDelete.accept(selected()));
        exportButton.setOnAction(e -> onExport.accept(currentData()));
        for (Button optional : List.of(editButton, deleteButton, exportButton)) {
            optional.setVisible(false);
            optional.setManaged(false);
        }
        return new ToolBar(searchField, searchButton, editButton, deleteButton, exportButton);
    }

    private T selected() {
        return table.getSelectionModel().getSelectedItem();
    }

    private void updateState() {
        boolean nothingSelected = selected() == null;
        editButton.setDisable(nothingSelected);
        deleteButton.setDisable(nothingSelected);
        exportButton.setDisable(table.getItems().isEmpty());
        int index = table.getSelectionModel().getSelectedIndex();
        status.setText((index + 1) + "/" + table.getItems().size());
    }

    private TableColumn<T, String> column(ColumnSpec<T> spec) {
        TableColumn<T, String> column = new TableColumn<>(spec.title());
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(nullSafe(spec.value().apply(cell.getValue()))));
        column.setCellFactory(c -> new SignedAmountCell<>());
        return column;
    }

    private static String nullSafe(String value) {
        return value == null ? "" : value;
    }
}
