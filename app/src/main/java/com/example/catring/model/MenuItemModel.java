package com.example.catring.model;

// Rename this class to avoid conflict with android.view.MenuItem
public class MenuItemModel {
    private String itemId;
    private String catererId;
    private String name;
    private double price;
    private String type; // "veg", "non-veg"
    private boolean isSelected; // Used for UI selection tracking (not stored in database)
    private int quantity; // For order tracking (not stored in database)

    public MenuItemModel() {
        // Empty constructor needed for Firestore
    }

    public MenuItemModel(String itemId, String catererId, String name, double price, String type) {
        this.itemId = itemId;
        this.catererId = catererId;
        this.name = name;
        this.price = price;
        this.type = type;
        this.isSelected = false;
        this.quantity = 0;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getCatererId() {
        return catererId;
    }

    public void setCatererId(String catererId) {
        this.catererId = catererId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
