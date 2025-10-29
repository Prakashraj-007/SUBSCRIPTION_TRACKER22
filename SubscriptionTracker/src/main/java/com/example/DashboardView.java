package com.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class DashboardView extends Application {

    private int userId;

    public DashboardView(int userId) {
        this.userId = userId;
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Dashboard - Subscription Manager");

        Label titleLabel = new Label("Subscription Manager");
        titleLabel.setFont(Font.font("Verdana", 36));
        titleLabel.setTextFill(Color.web("#333"));
        titleLabel.setEffect(new DropShadow(5, Color.rgb(0, 0, 0, 0.3)));

        VBox layout = new VBox(25);
        layout.setPadding(new Insets(50));
        layout.setAlignment(Pos.TOP_CENTER);

        // Buttons
        Button addBtn = createButton("Add Subscription", "#6c63ff");
        addBtn.setOnAction(e -> AddSubscriptionView.display(userId));

        Button viewBtn = createButton("View Subscriptions", "#4caf50");
        viewBtn.setOnAction(e -> ViewSubscriptionsView.display(userId));

        Button analyzeBtn = createButton("Analyze Subscriptions", "#ff7043");
        analyzeBtn.setOnAction(e -> AnalyzeView.display(userId));

        Button budgetBtn = createButton("Set Budget", "#2196f3");
        budgetBtn.setOnAction(e -> setBudget());

        Button alertBtn = createButton("Subscription Alerts", "#ff9800");
        alertBtn.setOnAction(e -> AlertView.display(userId));

        layout.getChildren().addAll(titleLabel, addBtn, viewBtn, analyzeBtn, budgetBtn, alertBtn);

        Scene scene = new Scene(layout, 750, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private Button createButton(String text, String color) {
        Button btn = new Button(text);
        btn.setFont(Font.font("Verdana", 18));
        btn.setPrefWidth(320);
        btn.setPrefHeight(60);
        btn.setStyle("-fx-background-color:" + color + "; -fx-text-fill:white; -fx-background-radius:25; -fx-cursor:hand;");
        DropShadow shadow = new DropShadow(5, Color.rgb(0,0,0,0.25));
        btn.setEffect(shadow);

        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: derive(" + color + ", 20%); -fx-text-fill:white; -fx-background-radius:25; -fx-cursor:hand;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color:" + color + "; -fx-text-fill:white; -fx-background-radius:25; -fx-cursor:hand;"));

        return btn;
    }

    private void setBudget() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Set Monthly Budget");
        dialog.setHeaderText("Enter your monthly subscription budget:");
        dialog.showAndWait().ifPresent(value -> {
            try {
                double budget = Double.parseDouble(value);
                Settings.setMonthlyBudget(userId, budget);
                showAlert(Alert.AlertType.INFORMATION, "Budget set to ₹" + budget);
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Invalid number!");
            }
        });
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
