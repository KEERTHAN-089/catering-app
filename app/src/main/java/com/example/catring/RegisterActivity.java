package com.example.catring;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.catring.util.FirebaseUtil;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {
    
    private EditText etName;
    private EditText etEmail;
    private EditText etPassword;
    private RadioButton rbCustomer;
    private RadioButton rbCaterer;
    private Button btnRegister;
    private ProgressBar progressBar;
    private TextView tvLogin;
    
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        
        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        
        // Initialize views
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        rbCustomer = findViewById(R.id.rbCustomer);
        rbCaterer = findViewById(R.id.rbCaterer);
        btnRegister = findViewById(R.id.btnRegister);
        progressBar = findViewById(R.id.progressBar);
        tvLogin = findViewById(R.id.tvLogin);
        
        // Set click listeners
        btnRegister.setOnClickListener(v -> validateAndRegister());
        tvLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }
    
    private void validateAndRegister() {
        // Get input values
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        boolean isCaterer = rbCaterer.isChecked();
        
        // Validate input
        if (TextUtils.isEmpty(name)) {
            etName.setError("Name is required");
            etName.requestFocus();
            return;
        }
        
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }
        
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please provide a valid email");
            etEmail.requestFocus();
            return;
        }
        
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }
        
        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }
        
        // Disable button to prevent multiple clicks
        btnRegister.setEnabled(false);
        
        // Call register method
        registerUser(email, password, name, isCaterer);
    }
    
    private void registerUser(String email, String password, String name, boolean isCaterer) {
        progressBar.setVisibility(View.VISIBLE);
        
        mAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    // Get the current user
                    FirebaseUser firebaseUser = mAuth.getCurrentUser();
                    String userId = firebaseUser.getUid();
                    
                    // Create user object to store in Firestore
                    Map<String, Object> user = new HashMap<>();
                    user.put("id", userId);
                    user.put("name", name);
                    user.put("email", email);
                    user.put("role", isCaterer ? "caterer" : "customer");
                    
                    // First save to users collection (general collection)
                    db.collection(FirebaseUtil.USERS_COLLECTION)
                        .document(userId)
                        .set(user)
                        .addOnSuccessListener(aVoid -> {
                            // Then save to role-specific collection
                            String collection = isCaterer ? FirebaseUtil.CATERERS_COLLECTION : FirebaseUtil.CUSTOMERS_COLLECTION;
                            db.collection(collection)
                                .document(userId)
                                .set(user)
                                .addOnSuccessListener(aVoid2 -> {
                                    progressBar.setVisibility(View.GONE);
                                    // Navigate to the next screen
                                    navigateToAppropriateScreen(isCaterer);
                                })
                                .addOnFailureListener(e -> {
                                    progressBar.setVisibility(View.GONE);
                                    btnRegister.setEnabled(true);
                                    Toast.makeText(RegisterActivity.this, "Error saving user data: " + e.getMessage(), 
                                            Toast.LENGTH_SHORT).show();
                                });
                        })
                        .addOnFailureListener(e -> {
                            progressBar.setVisibility(View.GONE);
                            btnRegister.setEnabled(true);
                            Toast.makeText(RegisterActivity.this, "Error saving user data: " + e.getMessage(), 
                                    Toast.LENGTH_SHORT).show();
                        });
                } else {
                    progressBar.setVisibility(View.GONE);
                    btnRegister.setEnabled(true);
                    // Be more specific about the error
                    try {
                        throw task.getException();
                    } catch (FirebaseAuthUserCollisionException e) {
                        Toast.makeText(RegisterActivity.this, "Email already in use", Toast.LENGTH_SHORT).show();
                    } catch (FirebaseAuthWeakPasswordException e) {
                        Toast.makeText(RegisterActivity.this, "Password is too weak", Toast.LENGTH_SHORT).show();
                    } catch (FirebaseAuthInvalidCredentialsException e) {
                        Toast.makeText(RegisterActivity.this, "Invalid email format", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Toast.makeText(RegisterActivity.this, "Registration failed: " + e.getMessage(), 
                                Toast.LENGTH_SHORT).show();
                    }
                }
            });
    }

    // Helper method to navigate
    private void navigateToAppropriateScreen(boolean isCaterer) {
        Intent intent;
        if (isCaterer) {
            intent = new Intent(RegisterActivity.this, CatererDashboardActivity.class);
        } else {
            intent = new Intent(RegisterActivity.this, HomeActivity.class);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}