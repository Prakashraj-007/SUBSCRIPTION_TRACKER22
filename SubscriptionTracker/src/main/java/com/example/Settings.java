package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Settings {

    public static void setMonthlyBudget(int userId, double budget) {
        String sql = "REPLACE INTO budgets (user_id, monthly_budget) VALUES (?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setDouble(2, budget);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static double getMonthlyBudget(int userId) {
        String sql = "SELECT monthly_budget FROM budgets WHERE user_id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getDouble("monthly_budget");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
}
