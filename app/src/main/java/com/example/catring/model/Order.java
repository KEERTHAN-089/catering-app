package com.example.catring.model;

import com.google.firebase.Timestamp;
import java.util.Date;
import java.util.List;

public class Order {
    private String id;
    private String customerId;
    private String customerName;
    private String customerEmail;
    private String catererId;
    private String catererName;
    private List<CartItem> items;
    private double totalAmount;
    private String status;
    private long orderDate;
    private String deliveryAddress;
    private int numPeople;
    private Object eventDate;
    
    // Empty constructor for Firebase
    public Order() {
    }
    
    // Full constructor
    public Order(String id, String customerId, String customerName, String customerEmail,
                 String catererId, String catererName, List<CartItem> items, 
                 double totalAmount, String status, long orderDate, String deliveryAddress,
                 int numPeople, Object eventDate) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.catererId = catererId;
        this.catererName = catererName;
        this.items = items;
        this.totalAmount = totalAmount;
        this.status = status;
        this.orderDate = orderDate;
        this.deliveryAddress = deliveryAddress;
        this.numPeople = numPeople;
        this.eventDate = eventDate;
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    
    public String getCatererId() { return catererId; }
    public void setCatererId(String catererId) { this.catererId = catererId; }
    
    public String getCatererName() { return catererName; }
    public void setCatererName(String catererName) { this.catererName = catererName; }
    
    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }
    
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    
    // Alias for getTotalAmount to support both naming conventions
    public double getTotalPrice() { return totalAmount; }
    public void setTotalPrice(double totalPrice) { this.totalAmount = totalPrice; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public long getOrderDate() { return orderDate; }
    public void setOrderDate(Object orderDate) {
        if (orderDate instanceof Timestamp) {
            Timestamp ts = (Timestamp) orderDate;
            this.orderDate = ts.getSeconds() * 1000 + ts.getNanoseconds() / 1000000;
        } else if (orderDate instanceof Long) {
            this.orderDate = (Long) orderDate;
        } else {
            this.orderDate = 0L;
        }
    }

    public long getOrderDateAsLong() {
        return orderDate;
    }
    
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    
    public int getNumPeople() { return numPeople; }
    public void setNumPeople(int numPeople) { this.numPeople = numPeople; }
    
    public Object getEventDate() { return eventDate; }
    public void setEventDate(Object eventDate) { this.eventDate = eventDate; }

    public Date getEventDateAsDate() {
        if (eventDate instanceof Date) {
            return (Date) eventDate;
        } else if (eventDate instanceof Timestamp) {
            return ((Timestamp) eventDate).toDate();
        } else if (eventDate instanceof Number) {
            return new Date(((Number) eventDate).longValue());
        }
        return null;
    }
}
