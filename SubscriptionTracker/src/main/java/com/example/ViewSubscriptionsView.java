package com.example;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ViewSubscriptionsView {

    private static ObservableList<Subscription> data = FXCollections.observableArrayList();
    private static TableView<Subscription> table = new TableView<>();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static void display(int userId) {
        Stage window = new Stage();
        window.setTitle("View Subscriptions");

        // Search and filter controls
        TextField searchField = new TextField();
        searchField.setPromptText("Search by name or category");

        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All", "Active", "Inactive");
        statusFilter.setValue("All");

        Button refreshBtn = new Button("Refresh");
        Button exportBtn = new Button("Export CSV");

        HBox topBar = new HBox(10, searchField, statusFilter, refreshBtn, exportBtn);
        topBar.setPadding(new Insets(10));

        // Table columns
        TableColumn<Subscription, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Subscription, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Subscription, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<Subscription, LocalDate> startCol = new TableColumn<>("Start Date");
        startCol.setCellValueFactory(new PropertyValueFactory<>("startDate"));

        TableColumn<Subscription, LocalDate> endCol = new TableColumn<>("End Date");
        endCol.setCellValueFactory(new PropertyValueFactory<>("endDate"));

        TableColumn<Subscription, Double> costCol = new TableColumn<>("Cost");
        costCol.setCellValueFactory(new PropertyValueFactory<>("cost"));

        TableColumn<Subscription, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Action column (Edit/Delete)
        TableColumn<Subscription, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn = new Button("Edit");
            private final Button deleteBtn = new Button("Delete");

            {
                editBtn.setOnAction(e -> {
                    Subscription selected = getTableView().getItems().get(getIndex());
                    AddSubscriptionView.display(userId, selected); // Open edit form
                    loadSubscriptions(userId);
                });

                deleteBtn.setOnAction(e -> {
                    Subscription selected = getTableView().getItems().get(getIndex());
                    deleteSubscription(selected, userId);
                });
            }

            private final HBox pane = new HBox(10, editBtn, deleteBtn);
            {
                pane.setPadding(new Insets(5));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });

        table.getColumns().addAll(idCol, nameCol, categoryCol, startCol, endCol, costCol, statusCol, actionCol);

        loadSubscriptions(userId);

        // Search and filter
        searchField.textProperty().addListener((obs, old, newValue) -> filterData(userId, searchField.getText(), statusFilter.getValue()));
        statusFilter.valueProperty().addListener((obs, old, newValue) -> filterData(userId, searchField.getText(), statusFilter.getValue()));
        refreshBtn.setOnAction(e -> loadSubscriptions(userId));

        exportBtn.setOnAction(e -> exportCSV(window));

        // Reminder alert (subscriptions ending in 3 days)
        checkReminders(userId);

        Button backBtn = new Button("Back");
        backBtn.setOnAction(e -> window.close());
        VBox bottomBox = new VBox(10, backBtn);
        bottomBox.setPadding(new Insets(10));

        BorderPane layout = new BorderPane();
        layout.setTop(topBar);
        layout.setCenter(table);
        layout.setBottom(bottomBox);

        Scene scene = new Scene(layout, 900, 500);
        window.setScene(scene);
        window.show();
    }

    private static void loadSubscriptions(int userId) {
        data.clear();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM subscriptions WHERE user_id=?")) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                LocalDate startDate = rs.getDate("start_date") != null ? rs.getDate("start_date").toLocalDate() : null;
                LocalDate endDate = rs.getDate("end_date") != null ? rs.getDate("end_date").toLocalDate() : null;

                data.add(new Subscription(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        startDate,
                        endDate,
                        rs.getDouble("cost"),
                        rs.getString("status")
                ));
            }
            table.setItems(data);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private static void filterData(int userId, String search, String statusFilter) {
        ObservableList<Subscription> filtered = FXCollections.observableArrayList();
        for (Subscription s : data) {
            boolean matchesSearch = s.getName().toLowerCase().contains(search.toLowerCase()) ||
                    s.getCategory().toLowerCase().contains(search.toLowerCase());
            boolean matchesStatus = statusFilter.equals("All") || s.getStatus().equalsIgnoreCase(statusFilter);
            if (matchesSearch && matchesStatus) {
                filtered.add(s);
            }
        }
        table.setItems(filtered);
    }

    private static void deleteSubscription(Subscription s, int userId) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Delete subscription " + s.getName() + "?",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait();
        if (confirm.getResult() == ButtonType.YES) {
            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("DELETE FROM subscriptions WHERE id=?")) {
                stmt.setInt(1, s.getId());
                stmt.executeUpdate();
                loadSubscriptions(userId);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    private static void exportCSV(Stage window) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Subscriptions CSV");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV files", "*.csv"));
        var file = chooser.showSaveDialog(window);
        if (file != null) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                writer.println("ID,Name,Category,Start Date,End Date,Cost,Status");
                for (Subscription s : data) {
                    String start = s.getStartDate() != null ? s.getStartDate().format(DATE_FORMATTER) : "";
                    String end = s.getEndDate() != null ? s.getEndDate().format(DATE_FORMATTER) : "";
                    writer.printf("%d,%s,%s,%s,%s,%.2f,%s%n",
                            s.getId(),
                            s.getName(),
                            s.getCategory(),
                            start,
                            end,
                            s.getCost(),
                            s.getStatus());
                }
                new Alert(Alert.AlertType.INFORMATION, "Exported successfully!").showAndWait();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    private static void checkReminders(int userId) {
        LocalDate today = LocalDate.now();
        for (Subscription s : data) {
            if (s.getEndDate() != null && !s.getStatus().equalsIgnoreCase("Inactive")) {
                long days = java.time.temporal.ChronoUnit.DAYS.between(today, s.getEndDate());
                if (days >= 0 && days <= 3) {
                    new Alert(Alert.AlertType.WARNING,
                            "Reminder: Subscription \"" + s.getName() + "\" ends in " + days + " days!")
                            .showAndWait();
                }
            }
        }
    }
}
