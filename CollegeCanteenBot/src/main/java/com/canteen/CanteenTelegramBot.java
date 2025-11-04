package com.canteen;

// TelegramBot.java (Framework - requires TelegramBots library)
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import java.util.HashMap;
import java.util.Map;

public class CanteenTelegramBot extends TelegramLongPollingBot {
    
    private CanteenService canteenService;
    private HashMap<Long, HashMap<String, Integer>> userCarts; // userId -> cart
    
    public CanteenTelegramBot() {
        this.canteenService = new CanteenService();
        this.userCarts = new HashMap<>();
    }
    
    @Override
    public String getBotUsername() {
        return "dbf322_bot"; // Replace with your bot username
    }
    
    @Override
    public String getBotToken() {
        return "7509463056:AAHtksVF_DZwfhAufsYNUSl8eaK34k64s0Q"; // Replace with your actual bot token
    }
    
    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();
            
            handleCommand(chatId, messageText);
        }
    }
    
    private void handleCommand(long chatId, String text) {
        String[] parts = text.split(" ");
        String command = parts[0].toLowerCase();
        
        try {
            switch (command) {
                case "/start":
                    sendMessage(chatId, "🎓 Welcome to College Canteen Bot! 🍽️\n\n" +
                        "Commands:\n" +
                        "/menu - View available items\n" +
                        "/add <item> <quantity> - Add item to cart\n" +
                        "/cart - View your cart\n" +
                        "/order - Place your order\n" +
                        "/load - Check current canteen load\n" +
                        "/clear - Clear your cart");
                    break;
                    
                case "/menu":
                    sendMessage(chatId, canteenService.getMenuString());
                    break;
                    
                case "/add":
                    if (parts.length < 3) {
                        sendMessage(chatId, "Usage: /add <item_key> <quantity>\nExample: /add tea 2");
                    } else {
                        addToCart(chatId, parts[1], Integer.parseInt(parts[2]));
                    }
                    break;
                    
                case "/cart":
                    showCart(chatId);
                    break;
                    
                case "/order":
                    placeOrder(chatId);
                    break;
                    
                case "/load":
                    sendMessage(chatId, canteenService.getLoadStatus());
                    break;
                    
                case "/clear":
                    userCarts.remove(chatId);
                    sendMessage(chatId, "🗑️ Cart cleared!");
                    break;
                    
                default:
                    sendMessage(chatId, "Unknown command. Type /start for help.");
            }
        } catch (Exception e) {
            sendMessage(chatId, "❌ Error: " + e.getMessage());
        }
    }
    
    private void addToCart(long chatId, String itemKey, int quantity) {
        if (!canteenService.isItemAvailable(itemKey)) {
            MenuItem item = canteenService.getMenuItem(itemKey);
            if (item == null) {
                sendMessage(chatId, "❌ Item not found! Use /menu to see available items.");
            } else {
                sendMessage(chatId, "❌ Sorry! " + item.getName() + " is currently unavailable.");
            }
            return;
        }
        
        HashMap<String, Integer> cart = userCarts.getOrDefault(chatId, new HashMap<>());
        cart.put(itemKey.toLowerCase(), cart.getOrDefault(itemKey.toLowerCase(), 0) + quantity);
        userCarts.put(chatId, cart);
        
        MenuItem item = canteenService.getMenuItem(itemKey);
        sendMessage(chatId, String.format("✅ Added %dx %s to cart!", quantity, item.getName()));
    }
    
    private void showCart(long chatId) {
        HashMap<String, Integer> cart = userCarts.get(chatId);
        
        if (cart == null || cart.isEmpty()) {
            sendMessage(chatId, "🛒 Your cart is empty!");
            return;
        }
        
        StringBuilder sb = new StringBuilder("🛒 *YOUR CART*\n\n");
        double total = 0.0;
        
        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            MenuItem item = canteenService.getMenuItem(entry.getKey());
            int qty = entry.getValue();
            double itemTotal = item.getPrice() * qty;
            total += itemTotal;
            
            sb.append(String.format("• %s x%d - ₹%.2f\n", item.getName(), qty, itemTotal));
        }
        
        sb.append(String.format("\n*Total: ₹%.2f*\n\n", total));
        sb.append("Use /order to place your order!");
        
        sendMessage(chatId, sb.toString());
    }
    
    private void placeOrder(long chatId) {
        HashMap<String, Integer> cart = userCarts.get(chatId);
        
        if (cart == null || cart.isEmpty()) {
            sendMessage(chatId, "❌ Your cart is empty! Add items first using /add");
            return;
        }
        
        try {
            Order order = canteenService.createOrder(chatId, cart);
            
            StringBuilder sb = new StringBuilder("✅ *ORDER PLACED SUCCESSFULLY!*\n\n");
            sb.append(String.format("Order ID: `%s`\n\n", order.getOrderId()));
            sb.append("*Items:*\n");
            
            for (Map.Entry<String, Integer> entry : order.getItems().entrySet()) {
                MenuItem item = canteenService.getMenuItem(entry.getKey());
                sb.append(String.format("• %s x%d\n", item.getName(), entry.getValue()));
            }
            
            sb.append(String.format("\n💰 Total: ₹%.2f\n", order.getTotalPrice()));
            sb.append(String.format("⏱️ Estimated Wait Time: *%d minutes*\n\n", 
                order.getEstimatedWaitTime()));
            sb.append("📍 Please collect your order from the canteen counter.");
            
            sendMessage(chatId, sb.toString());
            
            // Clear cart after successful order
            userCarts.remove(chatId);
            
        } catch (Exception e) {
            sendMessage(chatId, "❌ " + e.getMessage());
        }
    }
    
    private void sendMessage(long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText(text);
        message.enableMarkdown(true);
        
        try {
            execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}
