package com.example.catring;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.example.catring.util.FirebaseUtil;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class CatererDashboardActivity extends AppCompatActivity {

    private TextView tvCatererName;
    private CardView cardManageMenu;
    private CardView cardViewOrders;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_caterer_dashboard);

        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Caterer Dashboard");
        }

        // Initialize views
        tvCatererName = findViewById(R.id.tvCatererName);
        cardManageMenu = findViewById(R.id.cardManageMenu);
        cardViewOrders = findViewById(R.id.cardViewOrders);

        // Load caterer data
        loadCatererData();

        // Set click listeners
        cardManageMenu.setOnClickListener(v -> {
            Intent intent = new Intent(CatererDashboardActivity.this, ManageMenuActivity.class);
            startActivity(intent);
        });

        cardViewOrders.setOnClickListener(v -> {
            Intent intent = new Intent(CatererDashboardActivity.this, CatererOrdersActivity.class);
            startActivity(intent);
        });
    }

    private void loadCatererData() {
        String userId = FirebaseUtil.getCurrentUserId();
        if (userId == null) return;

        FirebaseFirestore.getInstance().collection("caterers").document(userId).get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    String name = documentSnapshot.getString("name");
                    tvCatererName.setText("Welcome, " + name);
                }
            })
            .addOnFailureListener(e -> {
                // Handle error
            });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.caterer_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_logout) {
            // Sign out
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(CatererDashboardActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
