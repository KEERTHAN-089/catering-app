package com.example.catring;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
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

import com.example.catring.adapter.CatererAdapter;
import com.example.catring.model.Caterer;
import com.example.catring.util.FirebaseUtil;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private static final String TAG = "HomeActivity";
    
    private RecyclerView recyclerViewCaterers;
    private TextView tvEmpty;
    private ProgressBar progressBar;
    private FirebaseFirestore db;
    private List<Caterer> caterersList;
    private CatererAdapter adapter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        
        // Initialize Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Available Caterers");
            }
        }
        
        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        
        // Initialize views
        recyclerViewCaterers = findViewById(R.id.recyclerViewCaterers);
        tvEmpty = findViewById(R.id.tvEmpty);
        progressBar = findViewById(R.id.progressBar);
        
        // Initialize list and adapter
        caterersList = new ArrayList<>();
        adapter = new CatererAdapter(this, caterersList, this::navigateToMenu);
        
        // Setup RecyclerView
        recyclerViewCaterers.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewCaterers.setAdapter(adapter);
        
        // Load caterers
        loadCaterers();
    }
    
    private void loadCaterers() {
        progressBar.setVisibility(View.VISIBLE);
        
        // First try to load from Firebase
        db.collection("caterers")
            .get()
            .addOnCompleteListener(task -> {
                progressBar.setVisibility(View.GONE);
                
                if (task.isSuccessful() && !task.getResult().isEmpty()) {
                    caterersList.clear();
                    for (QueryDocumentSnapshot document : task.getResult()) {
                        Caterer caterer = document.toObject(Caterer.class);
                        caterersList.add(caterer);
                    }
                    updateUI();
                } else {
                    // If Firebase fetch fails or returns empty, use dummy data
                    loadDummyData();
                }
            })
            .addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(HomeActivity.this, "Error loading caterers: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Error loading caterers", e);
                loadDummyData();
            });
    }
    
    private void loadDummyData() {
        // Create some dummy caterers for testing
        caterersList.clear();
        caterersList.add(new Caterer("dummy_1", "Tasty Delights", "veg", "Specialized in vegetarian cuisine for all occasions."));
        caterersList.add(new Caterer("dummy_2", "Royal Feast", "non_veg", "Premium non-vegetarian catering for weddings and corporate events."));
        caterersList.add(new Caterer("dummy_3", "Green Leaf Caterers", "veg", "Organic vegetarian food with eco-friendly packaging."));
        caterersList.add(new Caterer("dummy_4", "Gourmet Kings", "mixed", "Wide variety of cuisines including Italian, Mexican, and Indian."));
        caterersList.add(new Caterer("dummy_5", "Spice Route Caterers", "mixed", "Authentic Indian cuisine with a modern twist. Available for both small and large events."));
        
        updateUI();
    }
    
    private void updateUI() {
        if (caterersList.isEmpty()) {
            recyclerViewCaterers.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            recyclerViewCaterers.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
            adapter.notifyDataSetChanged();
        }
    }
    
    private void navigateToMenu(Caterer caterer) {
        Intent intent = new Intent(this, MenuActivity.class);
        intent.putExtra("CATERER_ID", caterer.getId());
        intent.putExtra("CATERER_NAME", caterer.getName());
        intent.putExtra("CATERER_TYPE", caterer.getType());
        startActivity(intent);
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_my_orders) {
            startActivity(new Intent(this, MyOrdersActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, LoginActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
            finish();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
}