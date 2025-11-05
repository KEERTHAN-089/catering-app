package com.example.catring;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.catring.adapter.OrderItemAdapter;
import com.example.catring.model.CartItem;
import com.example.catring.model.Order;
import com.example.catring.model.OrderItem;
import com.example.catring.util.FirebaseUtil;
import com.example.catring.util.ValidationUtil;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class OrderActivity extends AppCompatActivity {
    
    private String catererId;
    private String catererName;
    private ArrayList<String> itemIds;
    private ArrayList<String> itemNames;
    private ArrayList<Double> itemPrices;
    private ArrayList<Integer> itemQuantities;
    private double totalPrice;
    
    private TextView tvCatererName;
    private TextView tvEventDate;
    private EditText etNumberOfPeople;
    private TextView tvTotalPrice;
    private Button btnSelectDate;
    private Button btnPlaceOrder;
    private ProgressBar progressBar;
    private RecyclerView rvOrderItems;
    
    private Calendar selectedDate;
    private SimpleDateFormat dateFormat;
    private NumberFormat currencyFormatter;
    private FirebaseFirestore db;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order);
        
        // Get data from intent
        catererId = getIntent().getStringExtra("CATERER_ID");
        catererName = getIntent().getStringExtra("CATERER_NAME");
        itemIds = getIntent().getStringArrayListExtra("ITEM_IDS");
        itemNames = getIntent().getStringArrayListExtra("ITEM_NAMES");
        
        // Fix for Double ArrayList - need to get as ArrayList<String> and convert
        ArrayList<String> priceStrings = getIntent().getStringArrayListExtra("ITEM_PRICES");
        itemPrices = new ArrayList<>();
        if (priceStrings != null) {
            for (String priceStr : priceStrings) {
                itemPrices.add(Double.parseDouble(priceStr));
            }
        }
        
        // Fix for Integer ArrayList - need to get as ArrayList<String> and convert
        ArrayList<String> quantityStrings = getIntent().getStringArrayListExtra("ITEM_QUANTITIES");
        itemQuantities = new ArrayList<>();
        if (quantityStrings != null) {
            for (String quantityStr : quantityStrings) {
                itemQuantities.add(Integer.parseInt(quantityStr));
            }
        }
        
        totalPrice = getIntent().getDoubleExtra("TOTAL_PRICE", 0);
        
        if (catererId == null || itemIds == null || itemIds.isEmpty()) {
            Toast.makeText(this, "Error: Invalid order data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Initialize Firestore
        db = FirebaseFirestore.getInstance();
        
        // Format helpers
        dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
        currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US);
        selectedDate = Calendar.getInstance();
        selectedDate.add(Calendar.DAY_OF_MONTH, 1); // Default to tomorrow
        
        // Setup toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.place_order);
        }
        
        // Initialize views
        tvCatererName = findViewById(R.id.tvCatererName);
        tvEventDate = findViewById(R.id.tvEventDate);
        etNumberOfPeople = findViewById(R.id.etNumberOfPeople);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        progressBar = findViewById(R.id.progressBar);
        rvOrderItems = findViewById(R.id.rvOrderItems);
        
        // Set caterer name and initial values
        tvCatererName.setText(catererName);
        tvEventDate.setText(dateFormat.format(selectedDate.getTime()));
        tvTotalPrice.setText(currencyFormatter.format(totalPrice));
        
        // Setup RecyclerView for order items
        setupOrderItemsList();
        
        // Set click listeners
        btnSelectDate.setOnClickListener(v -> showDatePicker());
        btnPlaceOrder.setOnClickListener(v -> placeOrder());
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    private void setupOrderItemsList() {
        List<OrderItem> orderItems = new ArrayList<>();
        
        for (int i = 0; i < itemIds.size(); i++) {
            OrderItem item = new OrderItem(
                    itemIds.get(i),
                    itemNames.get(i),
                    itemPrices.get(i),
                    itemQuantities.get(i)
            );
            orderItems.add(item);
        }
        
        OrderItemAdapter adapter = new OrderItemAdapter(orderItems);
        rvOrderItems.setLayoutManager(new LinearLayoutManager(this));
        rvOrderItems.setAdapter(adapter);
    }
    
    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(Calendar.YEAR, year);
                    selectedDate.set(Calendar.MONTH, month);
                    selectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    tvEventDate.setText(dateFormat.format(selectedDate.getTime()));
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );
        
        // Set min date to tomorrow
        Calendar minDate = Calendar.getInstance();
        minDate.add(Calendar.DAY_OF_MONTH, 1);
        datePickerDialog.getDatePicker().setMinDate(minDate.getTimeInMillis());
        
        datePickerDialog.show();
    }
    
    private void placeOrder() {
        String userId = FirebaseUtil.getCurrentUserId();
        if (userId == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Show loading
        progressBar.setVisibility(View.VISIBLE);
        btnPlaceOrder.setEnabled(false);
        
        // First, get the customer's name from Firestore
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("customers").document(userId)
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    String customerName = documentSnapshot.getString("name");
                    String customerEmail = documentSnapshot.getString("email");
                    
                    // Now create the order with customer name
                    createOrder(userId, customerName, customerEmail);
                } else {
                    progressBar.setVisibility(View.GONE);
                    btnPlaceOrder.setEnabled(true);
                    Toast.makeText(this, "Customer profile not found", Toast.LENGTH_SHORT).show();
                }
            })
            .addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
                btnPlaceOrder.setEnabled(true);
                Toast.makeText(this, "Error fetching customer data: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
            });
    }

    private void createOrder(String userId, String customerName, String customerEmail) {
        // Create order items list from the intent data
        List<CartItem> orderItems = new ArrayList<>();
        for (int i = 0; i < itemIds.size(); i++) {
            CartItem cartItem = new CartItem(
                itemIds.get(i),
                itemNames.get(i),
                itemPrices.get(i),
                itemQuantities.get(i),
                "" // imageUrl - can be added later if needed
            );
            orderItems.add(cartItem);
        }
        
        // Get event date and number of people
        String numPeopleStr = etNumberOfPeople.getText().toString().trim();
        int numPeople = numPeopleStr.isEmpty() ? 0 : Integer.parseInt(numPeopleStr);
        
        // Create order data
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("customerId", userId);
        orderData.put("customerName", customerName);
        orderData.put("customerEmail", customerEmail);
        orderData.put("catererId", catererId);
        orderData.put("catererName", catererName);
        orderData.put("items", orderItems);
        orderData.put("totalAmount", totalPrice);
        orderData.put("status", "pending");
        orderData.put("orderDate", System.currentTimeMillis());
        orderData.put("eventDate", selectedDate.getTimeInMillis());
        orderData.put("numPeople", numPeople);
        orderData.put("deliveryAddress", "");
        
        // Save order to Firestore
        db.collection("orders")
            .add(orderData)
            .addOnSuccessListener(documentReference -> {
                progressBar.setVisibility(View.GONE);
                btnPlaceOrder.setEnabled(true);
                
                Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_SHORT).show();
                finish();
            })
            .addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
                btnPlaceOrder.setEnabled(true);
                Toast.makeText(this, "Failed to place order: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
            });
    }
}
