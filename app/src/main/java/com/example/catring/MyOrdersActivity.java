package com.example.catring;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.catring.adapter.OrdersAdapter;
import com.example.catring.model.Order;
import com.example.catring.util.FirebaseUtil;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MyOrdersActivity extends AppCompatActivity {

    private RecyclerView rvOrders;
    private TextView tvNoOrders;
    private ProgressBar progressBar;
    private OrdersAdapter adapter;
    private List<Order> ordersList;
    private FirebaseFirestore db;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_orders);
        
        // Initialize views
        rvOrders = findViewById(R.id.rvOrders);
        tvNoOrders = findViewById(R.id.tvNoOrders);
        progressBar = findViewById(R.id.progressBar);
        
        // Find the toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.my_orders);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
        
        // Initialize Firestore and get current user ID
        db = FirebaseFirestore.getInstance();
        userId = FirebaseUtil.getCurrentUserId();
        
        if (userId == null) {
            Toast.makeText(this, "Error: User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Setup RecyclerView
        ordersList = new ArrayList<>();
        adapter = new OrdersAdapter(this, ordersList);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.setAdapter(adapter);
        
        // Load orders from Firestore
        loadOrders();
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    private void loadOrders() {
        progressBar.setVisibility(View.VISIBLE);
        ordersList.clear();
        
        db.collection(FirebaseUtil.ORDERS_COLLECTION)
            .whereEqualTo("customerId", userId)
            .orderBy("orderDate", Query.Direction.DESCENDING)
            .get()
            .addOnCompleteListener(task -> {
                progressBar.setVisibility(View.GONE);
                if (task.isSuccessful()) {
                    for (QueryDocumentSnapshot document : task.getResult()) {
                        Order order = document.toObject(Order.class);
                        if (order != null) {
                            order.setId(document.getId());
                            ordersList.add(order);
                        }
                    }
                    
                    if (ordersList.isEmpty()) {
                        tvNoOrders.setVisibility(View.VISIBLE);
                        rvOrders.setVisibility(View.GONE);
                    } else {
                        tvNoOrders.setVisibility(View.GONE);
                        rvOrders.setVisibility(View.VISIBLE);
                        adapter.updateData(ordersList);
                    }
                } else {
                    Toast.makeText(MyOrdersActivity.this, "Error loading orders: " + task.getException().getMessage(), 
                            Toast.LENGTH_SHORT).show();
                }
            });
    }
}
