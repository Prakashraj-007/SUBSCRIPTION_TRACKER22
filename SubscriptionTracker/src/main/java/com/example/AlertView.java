package com.example;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

public class AlertView {

    @SuppressWarnings("unchecked")
    public static void display(int userId) {
        Stage window = new Stage();
        window.setTitle("Subscription Alerts");

        TableView<Subscription> table = new TableView<>();
        ObservableList<Subscription> data = FXCollections.observableArrayList();

        TableColumn<Subscription, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Subscription, LocalDate> endCol = new TableColumn<>("End Date");
        endCol.setCellValueFactory(new PropertyValueFactory<>("endDate"));

        TableColumn<Subscription, Double> costCol = new TableColumn<>("Cost");
        costCol.setCellValueFactory(new PropertyValueFactory<>("cost"));

        table.getColumns().addAll(nameCol, endCol, costCol);

        double totalCost = 0;

        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM subscriptions WHERE status='Active' AND user_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            LocalDate today = LocalDate.now();

            while (rs.next()) {
                LocalDate endDate = rs.getDate("end_date").toLocalDate();
                double cost = rs.getDouble("cost");
                totalCost += cost;

                // Add subscriptions ending within 3 days
                if (!endDate.isBefore(today) && !endDate.isAfter(today.plusDays(3))) {
                    data.add(new Subscription(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("category"),
                            rs.getDate("start_date").toLocalDate(),
                            endDate,
                            cost,
                            rs.getString("status")
                    ));

                    // Alert for ending subscriptions
                    Alert alert = new Alert(Alert.AlertType.WARNING,
                            "Subscription \"" + rs.getString("name") + "\" ends on " + endDate + "!");
                    alert.showAndWait();
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }

        table.setItems(data);

        // ✅ Budget alert for user-specific budget
        double userBudget = Settings.getMonthlyBudget(userId);
        if (userBudget > 0 && totalCost > userBudget) {
            Alert budgetAlert = new Alert(Alert.AlertType.WARNING,
                    "Warning: Total subscription cost ₹" + totalCost +
                            " exceeds your budget ₹" + userBudget + "!");
            budgetAlert.showAndWait();
        }

        VBox layout = new VBox(10, table);
        layout.setStyle("-fx-padding: 20;");

        Scene scene = new Scene(layout, 500, 400);
        window.setScene(scene);
        window.show();
    }
}
