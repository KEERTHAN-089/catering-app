package com.example.catring.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.catring.CatererDashboardActivity;
import com.example.catring.HomeActivity;
import com.example.catring.LoginActivity;
import com.example.catring.R;
import com.example.catring.util.ValidationUtil;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class RegisterFragment extends Fragment {
    
    private TextInputEditText etName, etEmail, etPassword, etConfirmPassword;
    private RadioButton rbCustomer, rbCaterer;
    private Button btnRegister;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_register, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        
        // Initialize views
        etName = view.findViewById(R.id.etName);
        etEmail = view.findViewById(R.id.etEmail);
        etPassword = view.findViewById(R.id.etPassword);
        etConfirmPassword = view.findViewById(R.id.etConfirmPassword);
        rbCustomer = view.findViewById(R.id.rbCustomer);
        rbCaterer = view.findViewById(R.id.rbCaterer);
        btnRegister = view.findViewById(R.id.btnRegister);
        progressBar = view.findViewById(R.id.progressBar);
        
        // Set click listener for register button
        btnRegister.setOnClickListener(v -> registerUser());
    }
    
    private void registerUser() {
        String name = Objects.requireNonNull(etName.getText()).toString().trim();
        String email = Objects.requireNonNull(etEmail.getText()).toString().trim();
        String password = Objects.requireNonNull(etPassword.getText()).toString().trim();
        String confirmPassword = Objects.requireNonNull(etConfirmPassword.getText()).toString().trim();
        String role = rbCaterer.isChecked() ? "caterer" : "customer";
        
        Log.d("RegisterFragment", "Attempting registration: " + email + ", role: " + role);
        
        // Validate inputs
        if (name.isEmpty() || name.length() < 2) {
            etName.setError("Please enter a valid name (min 2 characters)");
            etName.requestFocus();
            Log.w("RegisterFragment", "Validation failed: Invalid name");
            return;
        }
        
        if (!ValidationUtil.isValidEmail(email)) {
            etEmail.setError("Please enter a valid email");
            etEmail.requestFocus();
            Log.w("RegisterFragment", "Validation failed: Invalid email");
            return;
        }
        
        if (!ValidationUtil.isValidPassword(password)) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            Log.w("RegisterFragment", "Validation failed: Invalid password");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            Log.w("RegisterFragment", "Validation failed: Passwords don't match");
            return;
        }
        
        Log.d("RegisterFragment", "All validations passed, creating user...");
        
        // Show progress bar and disable register button
        progressBar.setVisibility(View.VISIBLE);
        btnRegister.setEnabled(false);
        
        // Create user with email and password
        mAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult() != null && task.getResult().getUser() != null) {
                    String userId = task.getResult().getUser().getUid();
                    Log.d("RegisterFragment", "User created successfully: " + userId);
                    
                    // Save user data to Firestore
                    saveUserToFirestore(userId, name, email, role);
                } else {
                    progressBar.setVisibility(View.GONE);
                    btnRegister.setEnabled(true);
                    
                    String errorMessage = "Registration failed";
                    if (task.getException() != null) {
                        errorMessage = task.getException().getMessage();
                        Log.e("RegisterFragment", "Registration error: " + errorMessage, task.getException());
                    }
                    
                    if (getContext() != null) {
                        Toast.makeText(getContext(), errorMessage, Toast.LENGTH_LONG).show();
                    }
                }
            })
            .addOnFailureListener(e -> {
                Log.e("RegisterFragment", "Registration failed completely", e);
                progressBar.setVisibility(View.GONE);
                btnRegister.setEnabled(true);
                
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Registration failed: " + e.getMessage(), 
                            Toast.LENGTH_LONG).show();
                }
            });
    }
    
    private void saveUserToFirestore(String userId, String name, String email, String role) {
        Log.d("RegisterFragment", "Saving user to Firestore: " + userId);
        
        // Create user data map
        Map<String, Object> userData = new HashMap<>();
        userData.put("id", userId);
        userData.put("name", name);
        userData.put("email", email);
        userData.put("role", role);
        userData.put("createdAt", System.currentTimeMillis());
        
        // Determine collection based on role
        String collection = role.equals("caterer") ? "caterers" : "customers";
        
        Log.d("RegisterFragment", "Saving to collection: " + collection);
        
        // Save to Firestore
        db.collection(collection).document(userId)
            .set(userData)
            .addOnSuccessListener(aVoid -> {
                Log.d("RegisterFragment", "User data saved successfully");
                progressBar.setVisibility(View.GONE);
                btnRegister.setEnabled(true);
                
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Registration successful!", Toast.LENGTH_SHORT).show();
                }
                
                // Navigate to appropriate screen directly
                navigateToDashboard(role);
            })
            .addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
                btnRegister.setEnabled(true);
                
                Log.e("RegisterFragment", "Error saving user data to Firestore", e);
                
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Error saving user data: " + e.getMessage(), 
                            Toast.LENGTH_LONG).show();
                }
            });
    }
    
    private void navigateToDashboard(String role) {
        Log.d("RegisterFragment", "Navigating to dashboard for role: " + role);
        
        if (getActivity() == null) {
            Log.e("RegisterFragment", "Cannot navigate: Activity is null");
            return;
        }
        
        Intent intent;
        if ("caterer".equals(role)) {
            intent = new Intent(getActivity(), CatererDashboardActivity.class);
        } else {
            intent = new Intent(getActivity(), HomeActivity.class);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        getActivity().finish();
    }
}
