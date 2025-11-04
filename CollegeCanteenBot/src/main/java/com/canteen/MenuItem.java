package com.canteen;

// MenuItem.java
class MenuItem {
    private String name;
    private double price;
    private int basePreparationTime; // in minutes
    private boolean available;
    
    public MenuItem(String name, double price, int basePreparationTime) {
        this.name = name;
        this.price = price;
        this.basePreparationTime = basePreparationTime;
        this.available = true;
    }
    
    // Getters and Setters
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getBasePreparationTime() { return basePreparationTime; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public void setPrice(double price) { this.price = price; }
    
    @Override
    public String toString() {
        return String.format("%s - ₹%.2f (Base prep time: %d min) %s", 
            name, price, basePreparationTime, available ? "✅" : "❌");
    }
}