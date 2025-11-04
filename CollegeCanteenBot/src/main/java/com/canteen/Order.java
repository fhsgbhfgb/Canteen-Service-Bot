package com.canteen;

// Order.java
import java.time.LocalDateTime;
import java.util.*;

class Order {
    private String orderId;
    private long userId;
    private HashMap<String, Integer> items; // item name -> quantity
    private double totalPrice;
    private int estimatedWaitTime;
    private LocalDateTime orderTime;
    private String status; // PENDING, PREPARING, READY, COMPLETED
    
    public Order(long userId) {
        this.orderId = "ORD" + System.currentTimeMillis();
        this.userId = userId;
        this.items = new HashMap<>();
        this.totalPrice = 0.0;
        this.orderTime = LocalDateTime.now();
        this.status = "PENDING";
    }
    
    public void addItem(String itemName, int quantity) {
        items.put(itemName, items.getOrDefault(itemName, 0) + quantity);
    }
    
    // Getters and Setters
    public String getOrderId() { return orderId; }
    public long getUserId() { return userId; }
    public HashMap<String, Integer> getItems() { return items; }
    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    public int getEstimatedWaitTime() { return estimatedWaitTime; }
    public void setEstimatedWaitTime(int time) { this.estimatedWaitTime = time; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getOrderTime() { return orderTime; }
}