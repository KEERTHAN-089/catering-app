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

import com.example.catring.adapter.CatererOrdersAdapter;
import com.example.catring.model.Order;
import com.example.catring.util.FirebaseUtil;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class CatererOrdersActivity extends AppCompatActivity implements CatererOrdersAdapter.OrderActionListener {

    private RecyclerView rvOrders;
    private TextView tvNoOrders;
    private ProgressBar progressBar;
    private FirebaseFirestore db;
    private List<Order> ordersList;
    private CatererOrdersAdapter adapter;
    private String catererId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_caterer_orders);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        catererId = FirebaseUtil.getCurrentUserId();

        if (catererId == null) {
            Toast.makeText(this, "Error: User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize views
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Manage Orders");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvOrders = findViewById(R.id.rvOrders);
        tvNoOrders = findViewById(R.id.tvNoOrders);
        progressBar = findViewById(R.id.progressBar);

        // Setup RecyclerView
        ordersList = new ArrayList<>();
        adapter = new CatererOrdersAdapter(this, ordersList, this);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.setAdapter(adapter);

        // Load orders
        loadOrders();
    }

    private void loadOrders() {
        progressBar.setVisibility(View.VISIBLE);
        ordersList.clear();

        db.collection(FirebaseUtil.ORDERS_COLLECTION)
                .whereEqualTo("catererId", catererId)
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
                            adapter.notifyDataSetChanged();
                        }
                    } else {
                        Toast.makeText(this, "Error loading orders", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onAcceptOrder(Order order) {
        updateOrderStatus(order.getId(), "Accepted");
    }

    @Override
    public void onRejectOrder(Order order) {
        updateOrderStatus(order.getId(), "Rejected");
    }

    private void updateOrderStatus(String orderId, String status) {
        progressBar.setVisibility(View.VISIBLE);
        DocumentReference orderRef = db.collection(FirebaseUtil.ORDERS_COLLECTION).document(orderId);
        
        orderRef.update("status", status)
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(CatererOrdersActivity.this, "Order " + status.toLowerCase(), Toast.LENGTH_SHORT).show();
                    loadOrders(); // Reload to refresh the list
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(CatererOrdersActivity.this, "Failed to update status", Toast.LENGTH_SHORT).show();
                });
    }
}
