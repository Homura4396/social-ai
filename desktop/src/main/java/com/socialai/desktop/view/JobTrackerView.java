package com.socialai.desktop.view;

import com.socialai.desktop.ApiClient;
import com.socialai.desktop.model.JobApplication;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class JobTrackerView extends BorderPane {

    private static final List<String> STATUSES =
            List.of("APPLIED", "ASSESSED", "INTERVIEWED", "OFFER_RECEIVED");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MMM d, yyyy");

    private final ObservableList<JobApplication> data = FXCollections.observableArrayList();
    private final TableView<JobApplication>      table = new TableView<>(data);
    private final Label   statusLabel = new Label();
    private final Button  undoBtn     = new Button("↩ Undo");
    private       String  sortBy      = "date";
    private       boolean hasUndo     = false;

    public JobTrackerView() {
        setTop(buildToolbar());
        setCenter(buildTable());
        fetchApplications();
    }

    // ── Toolbar ───────────────────────────────────────────────────────────────

    private VBox buildToolbar() {
        ToggleGroup sortGroup = new ToggleGroup();
        ToggleButton byDate   = new ToggleButton("By Date");
        ToggleButton byStatus = new ToggleButton("By Status");
        byDate.setToggleGroup(sortGroup);
        byStatus.setToggleGroup(sortGroup);
        byDate.setSelected(true);
        String toggleStyle = "-fx-cursor: hand;";
        byDate.setStyle(toggleStyle);
        byStatus.setStyle(toggleStyle);

        sortGroup.selectedToggleProperty().addListener((obs, old, next) -> {
            if (next == byDate)   { sortBy = "date";   fetchApplications(); }
            if (next == byStatus) { sortBy = "status"; fetchApplications(); }
        });

        undoBtn.setDisable(true);
        undoBtn.setStyle("-fx-cursor: hand;");
        undoBtn.setOnAction(e -> doUndo());

        Button addBtn = new Button("+ Add Application");
        addBtn.setStyle("-fx-background-color: #6366f1; -fx-text-fill: white; -fx-cursor: hand;");
        addBtn.setOnAction(e -> doAdd());

        statusLabel.setTextFill(Color.SALMON);

        HBox toolbar = new HBox(10, byDate, byStatus, undoBtn, addBtn, statusLabel);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(12, 16, 8, 16));

        Label title = new Label("Job Application Tracker");
        title.setStyle("-fx-font-size: 20; -fx-font-weight: bold;");
        title.setPadding(new Insets(12, 16, 0, 16));

        return new VBox(title, toolbar);
    }

    // ── Table ─────────────────────────────────────────────────────────────────

    private TableView<JobApplication> buildTable() {
        TableColumn<JobApplication, String> companyCol = new TableColumn<>("Company");
        companyCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCompanyName()));
        companyCol.setPrefWidth(240);

        TableColumn<JobApplication, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        statusCol.setPrefWidth(160);
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(statusLabel(s));
                setStyle("-fx-text-fill: " + statusColor(s) + "; -fx-font-weight: bold;");
            }
        });

        TableColumn<JobApplication, String> dateCol = new TableColumn<>("Applied Date");
        dateCol.setCellValueFactory(c -> {
            String d = c.getValue().getAppliedDate();
            if (d == null || d.isBlank()) return new SimpleStringProperty("-");
            try { return new SimpleStringProperty(LocalDate.parse(d).format(DATE_FMT)); }
            catch (Exception e) { return new SimpleStringProperty(d); }
        });
        dateCol.setPrefWidth(160);

        TableColumn<JobApplication, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setPrefWidth(180);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn   = new Button("Edit");
            private final Button deleteBtn = new Button("Delete");
            { editBtn.setStyle("-fx-cursor: hand; -fx-background-color: #6366f1; -fx-text-fill: white;");
              deleteBtn.setStyle("-fx-cursor: hand; -fx-background-color: #ef4444; -fx-text-fill: white;");
              HBox box = new HBox(8, editBtn, deleteBtn);
              editBtn.setOnAction(e -> doEdit(getTableView().getItems().get(getIndex())));
              deleteBtn.setOnAction(e -> doDelete(getTableView().getItems().get(getIndex())));
              setGraphic(box); }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : ((HBox) getGraphic()));
            }
        });

        table.getColumns().addAll(companyCol, statusCol, dateCol, actionsCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPadding(new Insets(0, 16, 16, 16));
        return table;
    }

    // ── API calls ─────────────────────────────────────────────────────────────

    private void fetchApplications() {
        statusLabel.setText("");
        ApiClient.getInstance().getJobApplications(sortBy)
                .whenComplete((list, err) -> Platform.runLater(() -> {
                    if (err != null) { statusLabel.setText("Failed to load."); return; }
                    data.setAll(list);
                }));
    }

    private void doAdd() {
        showDialog(null).ifPresent(req -> {
            ApiClient.getInstance()
                    .createJobApplication(req[0], req[1], req[2])
                    .whenComplete((app, err) -> Platform.runLater(() -> {
                        if (err != null) { statusLabel.setText("Failed to add."); }
                        else { hasUndo = true; undoBtn.setDisable(false); fetchApplications(); }
                    }));
        });
    }

    private void doEdit(JobApplication app) {
        showDialog(app).ifPresent(req -> {
            ApiClient.getInstance()
                    .updateJobApplication(app.getId(), req[0], req[1], req[2])
                    .whenComplete((updated, err) -> Platform.runLater(() -> {
                        if (err != null) { statusLabel.setText("Failed to update."); }
                        else { hasUndo = true; undoBtn.setDisable(false); fetchApplications(); }
                    }));
        });
    }

    private void doDelete(JobApplication app) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete application for " + app.getCompanyName() + "?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                ApiClient.getInstance().deleteJobApplication(app.getId())
                        .whenComplete((v, err) -> Platform.runLater(() -> {
                            if (err != null) { statusLabel.setText("Failed to delete."); }
                            else { hasUndo = true; undoBtn.setDisable(false); fetchApplications(); }
                        }));
            }
        });
    }

    private void doUndo() {
        ApiClient.getInstance().undoJobApplication()
                .whenComplete((resp, err) -> Platform.runLater(() -> {
                    if (err != null) { statusLabel.setTextFill(Color.SALMON); statusLabel.setText("Nothing to undo."); }
                    else {
                        hasUndo = resp.isHasMore();
                        undoBtn.setDisable(!hasUndo);
                        statusLabel.setTextFill(Color.GREEN);
                        statusLabel.setText("Undo successful.");
                        fetchApplications();
                    }
                }));
    }

    // ── Add/Edit dialog ───────────────────────────────────────────────────────

    /** Returns [companyName, status, appliedDate] or empty if cancelled. */
    private Optional<String[]> showDialog(JobApplication existing) {
        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add Application" : "Edit Application");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField companyField = new TextField(existing != null ? existing.getCompanyName() : "");
        companyField.setPromptText("Company name");

        ComboBox<String> statusBox = new ComboBox<>(FXCollections.observableArrayList(STATUSES));
        statusBox.setValue(existing != null ? existing.getStatus() : "APPLIED");

        DatePicker datePicker = new DatePicker(LocalDate.now());
        if (existing != null && existing.getAppliedDate() != null && !existing.getAppliedDate().isBlank()) {
            try { datePicker.setValue(LocalDate.parse(existing.getAppliedDate())); } catch (Exception ignored) {}
        }

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(12);
        grid.setPadding(new Insets(16));
        grid.addRow(0, new Label("Company:"),      companyField);
        grid.addRow(1, new Label("Status:"),       statusBox);
        grid.addRow(2, new Label("Applied Date:"), datePicker);

        dialog.getDialogPane().setContent(grid);

        Button okBtn = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okBtn.setDisable(true);
        companyField.textProperty().addListener((obs, o, n) -> okBtn.setDisable(n.trim().isEmpty()));

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                String date = datePicker.getValue() != null
                        ? datePicker.getValue().toString() : LocalDate.now().toString();
                return new String[]{companyField.getText().trim(), statusBox.getValue(), date};
            }
            return null;
        });

        return dialog.showAndWait();
    }

    // ── Util ──────────────────────────────────────────────────────────────────

    private String statusLabel(String s) {
        return switch (s) {
            case "APPLIED"        -> "Applied";
            case "ASSESSED"       -> "Assessed";
            case "INTERVIEWED"    -> "Interviewed";
            case "OFFER_RECEIVED" -> "Offer Received";
            default -> s;
        };
    }

    private String statusColor(String s) {
        return switch (s) {
            case "APPLIED"        -> "#3b82f6";
            case "ASSESSED"       -> "#f59e0b";
            case "INTERVIEWED"    -> "#a855f7";
            case "OFFER_RECEIVED" -> "#22c55e";
            default -> "black";
        };
    }
}
