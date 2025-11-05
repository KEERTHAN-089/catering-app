package com.example.catring;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem; // Keep this for Android's MenuItem
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.catring.adapter.MenuAdapter;
import com.example.catring.model.MenuItemData;
import com.example.catring.util.FirebaseUtil;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MenuActivity extends AppCompatActivity implements MenuAdapter.OnMenuItemClickListener {

    private String catererId;
    private String catererName;
    private RecyclerView rvMenuItems;
    private TextView tvCatererName;
    private TextView tvNoItems;
    private TextView tvPrice;
    private Button btnProceedToOrder;
    private ProgressBar progressBar;
    private MenuAdapter adapter;
    private List<MenuItemData> menuItems; // Use fully qualified name
    private FirebaseFirestore db;
    private NumberFormat currencyFormatter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);
        
        // Get caterer ID from intent
        catererId = getIntent().getStringExtra("CATERER_ID");
        catererName = getIntent().getStringExtra("CATERER_NAME");
        
        if (catererId == null) {
            Toast.makeText(this, "Error: Caterer not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Initialize Firestore
        db = FirebaseFirestore.getInstance();
        currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US);
        
        // Find the toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        
        // REMOVE OR COMMENT OUT THIS LINE:
        // setSupportActionBar(toolbar);
        
        // Instead, set title directly on toolbar
        toolbar.setTitle(catererName != null ? catererName : getString(R.string.menu_items));
        
        // Set up back navigation
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_revert);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
        
        // Initialize views
        tvCatererName = findViewById(R.id.tvCatererName);
        tvNoItems = findViewById(R.id.tvNoItems);
        rvMenuItems = findViewById(R.id.rvMenuItems);
        tvPrice = findViewById(R.id.tvPrice);
        btnProceedToOrder = findViewById(R.id.btnProceedToOrder);
        progressBar = findViewById(R.id.progressBar);
        
        // Set caterer name
        tvCatererName.setText(catererName);
        
        // Setup RecyclerView
        menuItems = new ArrayList<>();
        adapter = new MenuAdapter(menuItems, this);
        rvMenuItems.setLayoutManager(new LinearLayoutManager(this));
        rvMenuItems.setAdapter(adapter);
        
        // Set click listener for proceed button
        btnProceedToOrder.setOnClickListener(v -> proceedToOrder());
        
        // Load menu items from Firestore
        loadMenuItems();
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    private void loadMenuItems() {
        progressBar.setVisibility(View.VISIBLE);
        menuItems.clear();
        
        db.collection(FirebaseUtil.MENU_ITEMS_COLLECTION)
            .whereEqualTo("catererId", catererId)
            .get()
            .addOnCompleteListener(task -> {
                progressBar.setVisibility(View.GONE);
                if (task.isSuccessful()) {
                    for (QueryDocumentSnapshot document : task.getResult()) {
                        MenuItemData menuItem = document.toObject(MenuItemData.class); // Use fully qualified name
                        menuItems.add(menuItem);
                    }
                    
                    if (menuItems.isEmpty()) {
                        tvNoItems.setVisibility(View.VISIBLE);
                        rvMenuItems.setVisibility(View.GONE);
                    } else {
                        tvNoItems.setVisibility(View.GONE);
                        rvMenuItems.setVisibility(View.VISIBLE);
                        adapter.updateData(menuItems);
                    }
                } else {
                    Toast.makeText(MenuActivity.this, "Error loading menu items: " + task.getException().getMessage(), 
                            Toast.LENGTH_SHORT).show();
                }
            });
    }
    
    @Override
    public void onItemSelected(MenuItemData item, boolean isSelected) { // Use fully qualified name
        updateTotalPrice();
    }
    
    @Override
    public void onQuantityChanged(MenuItemData item, int quantity) { // Use fully qualified name
        updateTotalPrice();
    }
    
    private void updateTotalPrice() {
        double totalPrice = adapter.calculateTotalPrice();
        tvPrice.setText(currencyFormatter.format(totalPrice));
        
        // Enable/disable proceed button based on selection
        btnProceedToOrder.setEnabled(totalPrice > 0);
    }
    
    private void proceedToOrder() {
        List<MenuItemData> selectedItems = adapter.getSelectedItems(); // Use fully qualified name
        if (selectedItems.isEmpty()) {
            Toast.makeText(this, "Please select at least one item", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Create a list of selected items to pass to OrderActivity
        ArrayList<String> itemIds = new ArrayList<>();
        ArrayList<String> itemNames = new ArrayList<>();
        ArrayList<String> itemPrices = new ArrayList<>(); // Change to String ArrayList
        ArrayList<String> itemQuantities = new ArrayList<>(); // Change to String ArrayList
        
        for (MenuItemData item : selectedItems) { // Use fully qualified name
            itemIds.add(item.getItemId());
            itemNames.add(item.getName());
            itemPrices.add(String.valueOf(item.getPrice())); // Convert Double to String
            itemQuantities.add(String.valueOf(item.getQuantity())); // Convert Integer to String
        }
        
        // Start OrderActivity with selected items
        Intent intent = new Intent(MenuActivity.this, OrderActivity.class);
        intent.putExtra("CATERER_ID", catererId);
        intent.putExtra("CATERER_NAME", catererName);
        intent.putExtra("ITEM_IDS", itemIds);
        intent.putExtra("ITEM_NAMES", itemNames);
        intent.putExtra("ITEM_PRICES", itemPrices);
        intent.putExtra("ITEM_QUANTITIES", itemQuantities);
        intent.putExtra("TOTAL_PRICE", adapter.calculateTotalPrice());
        startActivity(intent);
    }
}
