package com.example.catring;

import android.content.Intent;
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

import com.example.catring.adapter.ManageMenuAdapter;
import com.example.catring.model.MenuItemData;
import com.example.catring.util.FirebaseUtil;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ManageMenuActivity extends AppCompatActivity implements ManageMenuAdapter.MenuItemActionListener {

    private RecyclerView rvMenuItems;
    private TextView tvNoItems;
    private ProgressBar progressBar;
    private FloatingActionButton fabAddItem;
    private ManageMenuAdapter adapter;
    private List<MenuItemData> menuItems;
    private FirebaseFirestore db;
    private String catererId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_menu);

        db = FirebaseFirestore.getInstance();
        catererId = FirebaseUtil.getCurrentUserId();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Manage Menu");

        rvMenuItems = findViewById(R.id.rvMenuItems);
        tvNoItems = findViewById(R.id.tvNoItems);
        progressBar = findViewById(R.id.progressBar);
        fabAddItem = findViewById(R.id.fabAddItem);

        menuItems = new ArrayList<>();
        adapter = new ManageMenuAdapter(this, menuItems, this);
        rvMenuItems.setLayoutManager(new LinearLayoutManager(this));
        rvMenuItems.setAdapter(adapter);

        fabAddItem.setOnClickListener(v -> {
            startActivity(new Intent(ManageMenuActivity.this, AddMenuItemActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMenuItems();
    }

    private void loadMenuItems() {
        progressBar.setVisibility(View.VISIBLE);
        tvNoItems.setVisibility(View.GONE);
        rvMenuItems.setVisibility(View.GONE);
        menuItems.clear();

        db.collection(FirebaseUtil.MENU_ITEMS_COLLECTION)
            .whereEqualTo("catererId", catererId)
            .get()
            .addOnCompleteListener(task -> {
                progressBar.setVisibility(View.GONE);
                if (task.isSuccessful()) {
                    for (QueryDocumentSnapshot document : task.getResult()) {
                        menuItems.add(document.toObject(MenuItemData.class));
                    }
                    adapter.notifyDataSetChanged();

                    if (menuItems.isEmpty()) {
                        tvNoItems.setVisibility(View.VISIBLE);
                    } else {
                        rvMenuItems.setVisibility(View.VISIBLE);
                    }
                } else {
                    Toast.makeText(this, "Failed to load menu items.", Toast.LENGTH_SHORT).show();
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
    public void onEditItem(MenuItemData item) {
        // Placeholder for edit action
        Toast.makeText(this, "Edit coming soon", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteItem(MenuItemData item) {
        // Delete from Firestore and refresh
        FirebaseFirestore.getInstance()
            .collection(com.example.catring.util.FirebaseUtil.MENU_ITEMS_COLLECTION)
            .document(item.getItemId())
            .delete()
            .addOnSuccessListener(aVoid -> {
                Toast.makeText(ManageMenuActivity.this, "Item deleted", Toast.LENGTH_SHORT).show();
                // Reload items
                loadMenuItems();
            })
            .addOnFailureListener(e ->
                Toast.makeText(ManageMenuActivity.this, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
            );
    }
}
