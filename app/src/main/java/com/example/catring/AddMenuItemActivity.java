package com.example.catring;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.catring.model.MenuItemData;
import com.example.catring.util.FirebaseUtil;
import com.example.catring.util.ValidationUtil;
import com.google.firebase.firestore.FirebaseFirestore;

public class AddMenuItemActivity extends AppCompatActivity {

    private EditText etItemName;
    private EditText etPrice;
    private EditText etDescription;
    private RadioGroup radioGroupType;
    private Button btnAddItem;
    private ProgressBar progressBar;
    
    private FirebaseFirestore db;
    private String catererId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_menu_item);
        
        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        catererId = FirebaseUtil.getCurrentUserId();
        
        if (catererId == null) {
            Toast.makeText(this, "Error: User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Setup toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Add Menu Item");
        }
        
        // Initialize views
        etItemName = findViewById(R.id.etItemName);
        etPrice = findViewById(R.id.etPrice);
        etDescription = findViewById(R.id.etDescription);
        radioGroupType = findViewById(R.id.radioGroupType);
        btnAddItem = findViewById(R.id.btnAddItem);
        progressBar = findViewById(R.id.progressBar);
        
        // Set click listener
        btnAddItem.setOnClickListener(v -> validateAndAddItem());
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    private void validateAndAddItem() {
        String name = etItemName.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        
        // Get selected food type
        int selectedId = radioGroupType.getCheckedRadioButtonId();
        RadioButton radioButton = findViewById(selectedId);
        String type = radioButton != null ? radioButton.getTag().toString() : "mixed";
        
        // Validate inputs
        if (name.isEmpty()) {
            etItemName.setError("Name is required");
            etItemName.requestFocus();
            return;
        }
        
        if (!ValidationUtil.isValidPrice(priceStr)) {
            etPrice.setError("Please enter a valid price");
            etPrice.requestFocus();
            return;
        }
        
        double price = Double.parseDouble(priceStr);
        
        // Disable button and show progress
        btnAddItem.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        
        // Create new menu item
        String itemId = db.collection(FirebaseUtil.MENU_ITEMS_COLLECTION).document().getId();
        MenuItemData menuItem = new MenuItemData(itemId, catererId, name, price, type);
        
        // Save to Firestore
        db.collection(FirebaseUtil.MENU_ITEMS_COLLECTION)
            .document(itemId)
            .set(menuItem)
            .addOnSuccessListener(aVoid -> {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AddMenuItemActivity.this, "Menu item added successfully", Toast.LENGTH_SHORT).show();
                finish();
            })
            .addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
                btnAddItem.setEnabled(true);
                Toast.makeText(AddMenuItemActivity.this, "Error adding menu item: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
    }
}
