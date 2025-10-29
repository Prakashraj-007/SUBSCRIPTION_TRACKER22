package com.example;

import java.time.LocalDate;

public class Subscription {
    private int id;
    private String name;
    private String category;
    private LocalDate startDate;
    private LocalDate endDate;
    private double cost;
    private String status;

    public Subscription(int id, String name, String category, LocalDate startDate, LocalDate endDate, double cost, String status) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.startDate = startDate;
        this.endDate = endDate;
        this.cost = cost;
        this.status = status;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public double getCost() { return cost; }
    public String getStatus() { return status; }

    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public void setCost(double cost) { this.cost = cost; }
    public void setStatus(String status) { this.status = status; }
}
