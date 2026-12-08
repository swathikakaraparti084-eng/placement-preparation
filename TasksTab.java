package com.placementtracker.ui;

import com.placementtracker.model.Task;
import com.placementtracker.storage.DataStore;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Tab to add, edit, filter and delete preparation tasks. */
public class TasksTab extends Tab {
    private static final List<String> CATEGORIES =
            List.of("Aptitude", "Coding / DSA", "Core CS", "Communication / HR", "Resume & Profile", "Other");
    private static final List<String> STATUSES = List.of("Not Started", "In Progress", "Completed");

    private final DataStore store;
    private final Runnable onChange;
    private final TableView<Task> table = new TableView<>();

    public TasksTab(DataStore store, Runnable onChange) {
        super("Preparation Tasks");
        setClosable(false);
        this.store = store;
        this.onChange = onChange;

        // Filters
        TextField search = new TextField();
        search.setPromptText("Search by title or category...");
        HBox.setHgrow(search, Priority.ALWAYS);
        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().add("All");
        statusFilter.getItems().addAll(STATUSES);
        statusFilter.setValue("All");

        FilteredList<Task> filtered = new FilteredList<>(store.getTasks(), t -> true);
        Runnable applyFilter = () -> {
            String q = search.getText().toLowerCase().trim();
            String st = statusFilter.getValue();
            filtered.setPredicate(t ->
                    ("All".equals(st) || t.getStatus().equals(st))
                            && (q.isEmpty() || t.getTitle().toLowerCase().contains(q)
                            || t.getCategory().toLowerCase().contains(q)));
        };
        search.textProperty().addListener((o, a, b) -> applyFilter.run());
        statusFilter.valueProperty().addListener((o, a, b) -> applyFilter.run());

        // Table
        table.getColumns().addAll(
                UiUtil.col("Category", "category", 150),
                UiUtil.col("Title", "title", 280),
                UiUtil.col("Due Date", "dueDate", 110),
                UiUtil.col("Status", "status", 110),
                UiUtil.col("Notes", "notes", 220));
        SortedList<Task> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);
        table.setPlaceholder(new Label("No tasks yet. Click 'Add Task' to start."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setOnMouseClicked(e -> { if (e.getClickCount() == 2) editSelected(); });
        VBox.setVgrow(table, Priority.ALWAYS);

        // Buttons
        Button add = new Button("Add Task");
        Button edit = new Button("Edit");
        Button done = new Button("Mark Completed");
        Button delete = new Button("Delete");
        add.setOnAction(e -> addTask());
        edit.setOnAction(e -> editSelected());
        done.setOnAction(e -> markCompleted());
        delete.setOnAction(e -> deleteSelected());

        HBox filters = new HBox(10, new Label("Filter:"), search, statusFilter);
        HBox buttons = new HBox(10, add, edit, done, delete);
        VBox root = new VBox(10, filters, table, buttons);
        root.setPadding(new Insets(15));
        setContent(root);
    }

    private void addTask() {
        showDialog(null).ifPresent(t -> {
            store.getTasks().add(t);
            changed();
        });
    }

    private void editSelected() {
        Task sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { UiUtil.warn("Select a task first."); return; }
        showDialog(sel).ifPresent(t -> {
            store.getTasks().set(store.getTasks().indexOf(sel), t);
            changed();
        });
    }

    private void markCompleted() {
        Task sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { UiUtil.warn("Select a task first."); return; }
        Task updated = new Task(sel.getCategory(), sel.getTitle(), sel.getDueDate(), "Completed", sel.getNotes());
        store.getTasks().set(store.getTasks().indexOf(sel), updated);
        changed();
    }

    private void deleteSelected() {
        Task sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { UiUtil.warn("Select a task first."); return; }
        if (UiUtil.confirm("Delete task \"" + sel.getTitle() + "\"?")) {
            store.getTasks().remove(sel);
            changed();
        }
    }

    private void changed() {
        store.save();
        onChange.run();
    }

    private Optional<Task> showDialog(Task existing) {
        Dialog<Task> d = new Dialog<>();
        d.setTitle(existing == null ? "Add Task" : "Edit Task");
        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        d.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        ComboBox<String> category = new ComboBox<>(FXCollections.observableArrayList(CATEGORIES));
        TextField title = new TextField();
        DatePicker due = new DatePicker(LocalDate.now().plusDays(7));
        ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList(STATUSES));
        TextArea notes = new TextArea();
        notes.setPrefRowCount(3);

        if (existing != null) {
            category.setValue(existing.getCategory());
            title.setText(existing.getTitle());
            due.setValue(existing.getDueDate());
            status.setValue(existing.getStatus());
            notes.setText(existing.getNotes());
        } else {
            category.getSelectionModel().selectFirst();
            status.getSelectionModel().selectFirst();
        }

        var g = UiUtil.form();
        g.addRow(0, new Label("Category"), category);
        g.addRow(1, new Label("Title"), title);
        g.addRow(2, new Label("Due Date"), due);
        g.addRow(3, new Label("Status"), status);
        g.addRow(4, new Label("Notes"), notes);
        d.getDialogPane().setContent(g);

        Node saveBtn = d.getDialogPane().lookupButton(saveType);
        saveBtn.addEventFilter(ActionEvent.ACTION, e -> {
            if (title.getText().isBlank() || due.getValue() == null) {
                UiUtil.warn("Title and due date are required.");
                e.consume();
            }
        });

        d.setResultConverter(bt -> bt == saveType
                ? new Task(category.getValue(), title.getText().trim(), due.getValue(),
                status.getValue(), notes.getText().trim())
                : null);
        return d.showAndWait();
    }
}
