package com.placementtracker.ui;

import com.placementtracker.model.Company;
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

/** Tab to track companies, drive dates and application status. */
public class CompaniesTab extends Tab {
    public static final List<String> STATUSES =
            List.of("Interested", "Applied", "Test Scheduled", "Interview", "Selected", "Rejected");

    private final DataStore store;
    private final Runnable onChange;
    private final TableView<Company> table = new TableView<>();

    public CompaniesTab(DataStore store, Runnable onChange) {
        super("Companies");
        setClosable(false);
        this.store = store;
        this.onChange = onChange;

        TextField search = new TextField();
        search.setPromptText("Search by company or role...");
        HBox.setHgrow(search, Priority.ALWAYS);
        FilteredList<Company> filtered = new FilteredList<>(store.getCompanies(), c -> true);
        search.textProperty().addListener((o, a, b) -> {
            String q = b.toLowerCase().trim();
            filtered.setPredicate(c -> q.isEmpty() || c.getName().toLowerCase().contains(q)
                    || c.getRole().toLowerCase().contains(q));
        });

        table.getColumns().addAll(
                UiUtil.col("Company", "name", 160),
                UiUtil.col("Role", "role", 150),
                UiUtil.col("Package (LPA)", "packageLpa", 100),
                UiUtil.col("Drive Date", "driveDate", 110),
                UiUtil.col("Status", "status", 120),
                UiUtil.col("Notes", "notes", 200));
        SortedList<Company> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);
        table.setPlaceholder(new Label("No companies yet. Click 'Add Company'."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setOnMouseClicked(e -> { if (e.getClickCount() == 2) editSelected(); });
        VBox.setVgrow(table, Priority.ALWAYS);

        Button add = new Button("Add Company");
        Button edit = new Button("Edit");
        Button delete = new Button("Delete");
        add.setOnAction(e -> showDialog(null).ifPresent(c -> { store.getCompanies().add(c); changed(); }));
        edit.setOnAction(e -> editSelected());
        delete.setOnAction(e -> deleteSelected());

        VBox root = new VBox(10, new HBox(10, new Label("Search:"), search), table, new HBox(10, add, edit, delete));
        root.setPadding(new Insets(15));
        setContent(root);
    }

    private void editSelected() {
        Company sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { UiUtil.warn("Select a company first."); return; }
        showDialog(sel).ifPresent(c -> {
            store.getCompanies().set(store.getCompanies().indexOf(sel), c);
            changed();
        });
    }

    private void deleteSelected() {
        Company sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { UiUtil.warn("Select a company first."); return; }
        if (UiUtil.confirm("Delete \"" + sel.getName() + "\"?")) {
            store.getCompanies().remove(sel);
            changed();
        }
    }

    private void changed() {
        store.save();
        onChange.run();
    }

    private Optional<Company> showDialog(Company existing) {
        Dialog<Company> d = new Dialog<>();
        d.setTitle(existing == null ? "Add Company" : "Edit Company");
        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        d.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        TextField name = new TextField();
        TextField role = new TextField();
        TextField pkg = new TextField();
        pkg.setPromptText("e.g. 6.5");
        DatePicker drive = new DatePicker(LocalDate.now().plusDays(14));
        ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList(STATUSES));
        TextArea notes = new TextArea();
        notes.setPrefRowCount(3);

        if (existing != null) {
            name.setText(existing.getName());
            role.setText(existing.getRole());
            pkg.setText(existing.getPackageLpa());
            drive.setValue(existing.getDriveDate());
            status.setValue(existing.getStatus());
            notes.setText(existing.getNotes());
        } else {
            status.getSelectionModel().selectFirst();
        }

        var g = UiUtil.form();
        g.addRow(0, new Label("Company"), name);
        g.addRow(1, new Label("Role"), role);
        g.addRow(2, new Label("Package (LPA)"), pkg);
        g.addRow(3, new Label("Drive Date"), drive);
        g.addRow(4, new Label("Status"), status);
        g.addRow(5, new Label("Notes"), notes);
        d.getDialogPane().setContent(g);

        Node saveBtn = d.getDialogPane().lookupButton(saveType);
        saveBtn.addEventFilter(ActionEvent.ACTION, e -> {
            if (name.getText().isBlank() || drive.getValue() == null) {
                UiUtil.warn("Company name and drive date are required.");
                e.consume();
            }
        });

        d.setResultConverter(bt -> bt == saveType
                ? new Company(name.getText().trim(), role.getText().trim(), pkg.getText().trim(),
                drive.getValue(), status.getValue(), notes.getText().trim())
                : null);
        return d.showAndWait();
    }
}
