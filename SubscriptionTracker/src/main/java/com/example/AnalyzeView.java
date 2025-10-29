package com.example;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;

public class AnalyzeView {

    public static void display(int userId) {
        Stage window = new Stage();
        window.setTitle("Analyze Subscriptions");

        double totalCost = 0;
        int totalSubs = 0;

        HashMap<String, Double> categoryCostMap = new HashMap<>();

        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT category, cost FROM subscriptions WHERE user_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                totalSubs++;
                String category = rs.getString("category");
                double cost = rs.getDouble("cost");
                totalCost += cost;

                // accumulate amount per category
                categoryCostMap.put(category, categoryCostMap.getOrDefault(category, 0.0) + cost);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error fetching data!").showAndWait();
        }

        double avgCost = totalSubs == 0 ? 0 : totalCost / totalSubs;

        // Summary labels
        Label totalLabel = new Label("Total Subscriptions: " + totalSubs);
        Label costLabel = new Label("Total Cost: ₹" + String.format("%.2f", totalCost) +
                " | Average Cost: ₹" + String.format("%.2f", avgCost));

        HBox summaryBox = new HBox(20, totalLabel, costLabel);
        summaryBox.setPadding(new Insets(10));

        // Pie Chart - Category-wise Amount
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        for (String category : categoryCostMap.keySet()) {
            double amount = categoryCostMap.get(category);
            pieChartData.add(new PieChart.Data(category + " (₹" + String.format("%.2f", amount) + ")", amount));
        }
        PieChart pieChart = new PieChart(pieChartData);
        pieChart.setTitle("Category-wise Spending (Amount)");
        pieChart.setLabelsVisible(true);
        pieChart.setLegendVisible(true);

        // Bar Chart - Category-wise Amount
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Category");
        yAxis.setLabel("Amount (₹)");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Category-wise Spending (Amount)");

        for (String category : categoryCostMap.keySet()) {
            javafx.scene.chart.XYChart.Series<String, Number> series = new javafx.scene.chart.XYChart.Series<>();
            series.setName(category);
            series.getData().add(new javafx.scene.chart.XYChart.Data<>(category, categoryCostMap.get(category)));
            barChart.getData().add(series);
        }

        VBox chartsBox = new VBox(20, pieChart, barChart);
        chartsBox.setPadding(new Insets(10));

        BorderPane layout = new BorderPane();
        layout.setTop(summaryBox);
        layout.setCenter(chartsBox);
        layout.setStyle("-fx-padding: 20;");

        Scene scene = new Scene(layout, 900, 600);
        window.setScene(scene);
        window.show();
    }
}
