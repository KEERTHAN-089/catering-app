package com.example.catring;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.catring.adapter.LoginRegisterPagerAdapter;
import com.example.catring.util.FirebaseUtil;
import com.example.catring.util.ValidationUtil;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {
    
    private static final String TAG = "LoginActivity";
    
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;

    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        Log.d(TAG, "onCreate: Starting LoginActivity");
        
        mAuth = FirebaseAuth.getInstance();

        // Check if user is already logged in
        if (FirebaseUtil.isLoggedIn()) {
            Log.d(TAG, "User already logged in, checking user type");
            handleSuccessfulLogin();
            return;
        }
        
        setContentView(R.layout.activity_login);
        
        // Initialize views
        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
        progressBar = findViewById(R.id.progressBar);
        
        try {
            etEmail = findViewById(R.id.etEmail);
            etPassword = findViewById(R.id.etPassword);
            btnLogin = findViewById(R.id.btnLogin);
        } catch (Exception e) {
            Log.e(TAG, "Error finding login form views", e);
            // Continue anyway as they might be in fragments
        }
        
        // Setup ViewPager with fragments if we're still showing the login screen
        setupViewPager();
        
        // Set click listener for login button if it exists
        if (btnLogin != null) {
            btnLogin.setOnClickListener(v -> validateAndLogin());
        }
    }
    
    private void setupViewPager() {
        try {
            LoginRegisterPagerAdapter adapter = new LoginRegisterPagerAdapter(this);
            viewPager.setAdapter(adapter);
            
            // Link TabLayout with ViewPager2
            new TabLayoutMediator(tabLayout, viewPager,
                    (tab, position) -> tab.setText(position == 0 ? "Login" : "Register")
            ).attach();
            
            Log.d(TAG, "Tabs and ViewPager setup complete");
        } catch (Exception e) {
            Log.e(TAG, "Error setting up ViewPager", e);
            Toast.makeText(this, "Error initializing login screen", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void validateAndLogin() {
        if (etEmail == null || etPassword == null) {
            Log.e(TAG, "Login form views not found");
            return;
        }
        
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (ValidationUtil.isValidEmail(email) && ValidationUtil.isValidPassword(password)) {
            // Proceed with login
            loginUser(email, password);
        } else {
            // Set errors on the respective fields
            if (!ValidationUtil.isValidEmail(email)) {
                etEmail.setError("Please enter a valid email");
                etEmail.requestFocus();
            } else {
                etPassword.setError("Password must be at least 6 characters");
                etPassword.requestFocus();
            }
        }
    }

    private void loginUser(String email, String password) {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        if (btnLogin != null) btnLogin.setEnabled(false);

        mAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                if (btnLogin != null) btnLogin.setEnabled(true);
                
                if (task.isSuccessful()) {
                    handleSuccessfulLogin();
                } else {
                    Toast.makeText(LoginActivity.this, "Authentication failed: " + 
                            (task.getException() != null ? task.getException().getMessage() : "Unknown error"), 
                            Toast.LENGTH_LONG).show();
                }
            });
    }

    // Called from LoginFragment when login is successful
    public void handleSuccessfulLogin() {
        String userId = FirebaseUtil.getCurrentUserId();
        if (userId == null) {
            Toast.makeText(this, "Error: No user logged in", Toast.LENGTH_SHORT).show();
            return;
        }
        
        Log.d(TAG, "Checking user type for: " + userId);
        
        // Check user role and navigate
        FirebaseUtil.getUserType(userId, new FirebaseUtil.UserTypeCallback() {
            @Override
            public void onUserTypeFound(String userType) {
                Log.d(TAG, "User type found: " + userType);
                Intent intent;
                if ("caterer".equals(userType)) {
                    intent = new Intent(LoginActivity.this, CatererDashboardActivity.class);
                } else {
                    intent = new Intent(LoginActivity.this, HomeActivity.class);
                }
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error determining user type", e);
                Toast.makeText(LoginActivity.this, "Error determining user type: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
