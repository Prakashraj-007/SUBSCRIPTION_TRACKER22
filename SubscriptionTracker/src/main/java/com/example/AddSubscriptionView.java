package com.example;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;

public class AddSubscriptionView {

    /**
     * Open form to add a new subscription for a specific user
     */
    public static void display(int userId) {
        openForm(userId, null);
    }

    /**
     * Open form to edit an existing subscription
     */
    public static void display(int userId, Subscription existing) {
        openForm(userId, existing);
    }

    /**
     * Shared method for Add & Edit
     */
    private static void openForm(int userId, Subscription existing) {
        Stage window = new Stage();
        window.setTitle(existing == null ? "Add Subscription" : "Edit Subscription");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(10);
        grid.setHgap(10);

        TextField nameField = new TextField();
        ComboBox<String> categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll("Entertainment", "Study", "Health", "Fitness", "Utilities", "Other");
        categoryBox.setValue("Entertainment");

        DatePicker startDatePicker = new DatePicker();
        DatePicker endDatePicker = new DatePicker();
        TextField costField = new TextField();

        // Pre-fill existing data if editing
        if (existing != null) {
            nameField.setText(existing.getName());
            categoryBox.setValue(existing.getCategory());
            startDatePicker.setValue(existing.getStartDate());
            endDatePicker.setValue(existing.getEndDate());
            costField.setText(String.valueOf(existing.getCost()));
        }

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Category:"), 0, 1);
        grid.add(categoryBox, 1, 1);
        grid.add(new Label("Start Date:"), 0, 2);
        grid.add(startDatePicker, 1, 2);
        grid.add(new Label("End Date:"), 0, 3);
        grid.add(endDatePicker, 1, 3);
        grid.add(new Label("Cost:"), 0, 4);
        grid.add(costField, 1, 4);

        Button saveBtn = new Button(existing == null ? "Save" : "Update");
        saveBtn.setOnAction(e -> {
            try (Connection conn = DBUtil.getConnection()) {
                LocalDate startDate = startDatePicker.getValue();
                LocalDate endDate = endDatePicker.getValue();
                LocalDate today = LocalDate.now();

                // Determine status automatically
                String status;
                if (startDate != null && endDate != null &&
                        (today.isEqual(startDate) || today.isAfter(startDate)) &&
                        (today.isEqual(endDate) || today.isBefore(endDate))) {
                    status = "Active";
                } else {
                    status = "Inactive";
                }

                if (existing == null) {
                    // Insert new subscription
                    String sql = "INSERT INTO subscriptions (user_id, name, category, start_date, end_date, cost, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setInt(1, userId);
                    stmt.setString(2, nameField.getText());
                    stmt.setString(3, categoryBox.getValue());
                    stmt.setDate(4, java.sql.Date.valueOf(startDate));
                    stmt.setDate(5, java.sql.Date.valueOf(endDate));
                    stmt.setDouble(6, Double.parseDouble(costField.getText()));
                    stmt.setString(7, status);
                    stmt.executeUpdate();
                    new Alert(Alert.AlertType.INFORMATION, "Subscription added successfully!").showAndWait();
                } else {
                    // Update existing subscription
                    String sql = "UPDATE subscriptions SET name=?, category=?, start_date=?, end_date=?, cost=?, status=? WHERE id=?";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setString(1, nameField.getText());
                    stmt.setString(2, categoryBox.getValue());
                    stmt.setDate(3, java.sql.Date.valueOf(startDate));
                    stmt.setDate(4, java.sql.Date.valueOf(endDate));
                    stmt.setDouble(5, Double.parseDouble(costField.getText()));
                    stmt.setString(6, status);
                    stmt.setInt(7, existing.getId());
                    stmt.executeUpdate();
                    new Alert(Alert.AlertType.INFORMATION, "Subscription updated successfully!").showAndWait();
                }

                window.close();
            } catch (Exception ex) {
                ex.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Error saving subscription!").showAndWait();
            }
        });

        Button backBtn = new Button("Cancel");
        backBtn.setOnAction(e -> window.close());

        grid.add(saveBtn, 0, 5);
        grid.add(backBtn, 1, 5);

        Scene scene = new Scene(grid, 450, 400);
        window.setScene(scene);
        window.show();
    }
}
