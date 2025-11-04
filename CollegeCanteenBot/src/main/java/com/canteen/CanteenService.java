package com.canteen;

// CanteenService.java
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

class CanteenService {
    // HashMap for storing menu items and their preparation times
    private HashMap<String, MenuItem> menu;
    
    // Track current orders to calculate load
    private ConcurrentHashMap<String, Order> activeOrders;
    
    // Load factor: affects waiting time calculation
    private static final double LOAD_MULTIPLIER = 1.5;
    private static final int MAX_CONCURRENT_ORDERS = 10;
    
    public CanteenService() {
        this.menu = new HashMap<>();
        this.activeOrders = new ConcurrentHashMap<>();
        initializeMenu();
    }
    
    // Initialize menu with sample items
    private void initializeMenu() {
        menu.put("tea", new MenuItem("Tea", 10.0, 3));
        menu.put("coffee", new MenuItem("Coffee", 15.0, 3));
        menu.put("samosa", new MenuItem("Samosa", 15.0, 5));
        menu.put("vada_pav", new MenuItem("Vada Pav", 20.0, 7));
        menu.put("sandwich", new MenuItem("Sandwich", 30.0, 10));
        menu.put("dosa", new MenuItem("Dosa", 40.0, 15));
        menu.put("idli", new MenuItem("Idli (2pcs)", 30.0, 8));
        menu.put("pav_bhaji", new MenuItem("Pav Bhaji", 50.0, 12));
        menu.put("maggi", new MenuItem("Maggi", 25.0, 8));
        menu.put("burger", new MenuItem("Burger", 35.0, 10));
    }
    
    // Get menu as formatted string
    public String getMenuString() {
        StringBuilder sb = new StringBuilder("🍽️ *CANTEEN MENU* 🍽️\n\n");
        int index = 1;
        
        for (Map.Entry<String, MenuItem> entry : menu.entrySet()) {
            MenuItem item = entry.getValue();
            if (item.isAvailable()) {
                sb.append(String.format("%d. *%s* - ₹%.2f\n   ⏱️ Base prep: %d min\n\n",
                    index++, item.getName(), item.getPrice(), item.getBasePreparationTime()));
            }
        }
        
        sb.append("\n💡 *Note:* Actual waiting time depends on current load!");
        return sb.toString();
    }
    
    // Check if item is available
    public boolean isItemAvailable(String itemKey) {
        MenuItem item = menu.get(itemKey.toLowerCase());
        return item != null && item.isAvailable();
    }
    
    // Get item details
    public MenuItem getMenuItem(String itemKey) {
        return menu.get(itemKey.toLowerCase());
    }
    
    // Calculate current load factor based on active orders
    public double getCurrentLoadFactor() {
        int orderCount = activeOrders.size();
        if (orderCount == 0) return 1.0;
        
        // Load increases exponentially with number of orders
        double loadFactor = 1.0 + (orderCount * 0.3);
        
        // Cap the load factor at a reasonable maximum
        return Math.min(loadFactor, 3.0);
    }
    
    // Calculate waiting time based on order and current load
    public int calculateWaitingTime(Order order) {
        int totalBaseTime = 0;
        
        // Calculate base preparation time for all items
        for (Map.Entry<String, Integer> entry : order.getItems().entrySet()) {
            MenuItem item = menu.get(entry.getKey().toLowerCase());
            if (item != null) {
                // Multiply by quantity, but with diminishing returns
                int quantity = entry.getValue();
                totalBaseTime += item.getBasePreparationTime() * 
                    (quantity <= 3 ? quantity : 3 + (quantity - 3) * 0.5);
            }
        }
        
        // Apply load multiplier based on current canteen load
        double loadFactor = getCurrentLoadFactor();
        int waitTime = (int) Math.ceil(totalBaseTime * loadFactor);
        
        return waitTime;
    }
    
    // Create and process order
    public Order createOrder(long userId, HashMap<String, Integer> items) throws Exception {
        // Validate items availability
        for (String itemKey : items.keySet()) {
            if (!isItemAvailable(itemKey)) {
                MenuItem item = menu.get(itemKey.toLowerCase());
                if (item == null) {
                    throw new Exception("Item '" + itemKey + "' not found in menu!");
                } else {
                    throw new Exception("Sorry! '" + item.getName() + "' is currently unavailable.");
                }
            }
        }
        
        // Create order
        Order order = new Order(userId);
        double totalPrice = 0.0;
        
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            String itemKey = entry.getKey().toLowerCase();
            int quantity = entry.getValue();
            MenuItem menuItem = menu.get(itemKey);
            
            order.addItem(itemKey, quantity);
            totalPrice += menuItem.getPrice() * quantity;
        }
        
        order.setTotalPrice(totalPrice);
        
        // Calculate waiting time based on current load
        int waitTime = calculateWaitingTime(order);
        order.setEstimatedWaitTime(waitTime);
        
        // Add to active orders
        activeOrders.put(order.getOrderId(), order);
        
        return order;
    }
    
    // Update item availability (for admin)
    public void updateItemAvailability(String itemKey, boolean available) {
        MenuItem item = menu.get(itemKey.toLowerCase());
        if (item != null) {
            item.setAvailable(available);
        }
    }
    
    // Add new item to menu (for admin)
    public void addMenuItem(String key, String name, double price, int prepTime) {
        menu.put(key.toLowerCase(), new MenuItem(name, price, prepTime));
    }
    
    // Remove item from menu (for admin)
    public void removeMenuItem(String itemKey) {
        menu.remove(itemKey.toLowerCase());
    }
    
    // Get order status
    public Order getOrder(String orderId) {
        return activeOrders.get(orderId);
    }
    
    // Complete order (remove from active orders)
    public void completeOrder(String orderId) {
        Order order = activeOrders.get(orderId);
        if (order != null) {
            order.setStatus("COMPLETED");
            activeOrders.remove(orderId);
        }
    }
    
    // Get current load status
    public String getLoadStatus() {
        int orderCount = activeOrders.size();
        double loadFactor = getCurrentLoadFactor();
        
        String loadLevel;
        if (loadFactor < 1.5) loadLevel = "🟢 LOW";
        else if (loadFactor < 2.0) loadLevel = "🟡 MEDIUM";
        else loadLevel = "🔴 HIGH";
        
        return String.format("📊 *Current Load Status*\n\n" +
            "Active Orders: %d\n" +
            "Load Level: %s\n" +
            "Wait Time Multiplier: %.1fx\n\n" +
            "⏱️ Orders may take longer during high load periods.",
            orderCount, loadLevel, loadFactor);
    }
    
    // Get all menu items (for admin)
    public HashMap<String, MenuItem> getAllMenuItems() {
        return menu;
    }
}