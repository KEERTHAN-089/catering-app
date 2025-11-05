package com.example.catring;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.catring.util.FirebaseUtil;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // Initialize Firebase Auth
        try {
            mAuth = FirebaseAuth.getInstance();
        } catch (Exception e) {
            Log.e(TAG, "Error initializing Firebase: " + e.getMessage());
            Toast.makeText(this, "Error initializing app: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Add a slight delay to ensure Firebase is ready
        new Handler(Looper.getMainLooper()).postDelayed(this::checkUserAndNavigate, 1000);
    }

    private void checkUserAndNavigate() {
        try {
            // Check if user is already logged in
            FirebaseUser currentUser = mAuth.getCurrentUser();
            if (currentUser != null) {
                // User is logged in, check role and navigate
                checkUserRoleAndNavigate(currentUser.getUid());
            } else {
                // User not logged in, go to login screen
                navigateToLogin();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error checking user: " + e.getMessage());
            Toast.makeText(this, "Error starting app: " + e.getMessage(), Toast.LENGTH_LONG).show();
            navigateToLogin(); // Default to login screen
        }
    }

    private void checkUserRoleAndNavigate(String userId) {
        FirebaseUtil.getUserType(userId, new FirebaseUtil.UserTypeCallback() {
            @Override
            public void onUserTypeFound(String userType) {
                if ("caterer".equals(userType)) {
                    startActivity(new Intent(MainActivity.this, CatererDashboardActivity.class));
                } else {
                    // Default to customer view
                    startActivity(new Intent(MainActivity.this, HomeActivity.class));
                }
                finish();
            }

            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error determining user type: " + e.getMessage());
                navigateToLogin();
            }
        });
    }

    private void navigateToLogin() {
        startActivity(new Intent(MainActivity.this, LoginActivity.class));
        finish();
    }
}
