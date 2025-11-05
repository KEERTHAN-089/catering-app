package com.example.catring.util;

import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class FirebaseUtil {
    private static final String TAG = "FirebaseUtil";
    
    // Collection names
    public static final String USERS_COLLECTION = "users";
    public static final String CATERERS_COLLECTION = "caterers";
    public static final String CUSTOMERS_COLLECTION = "customers";
    public static final String MENU_ITEMS_COLLECTION = "menuItems";
    public static final String ORDERS_COLLECTION = "orders";
    
    private static FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private static FirebaseFirestore db = FirebaseFirestore.getInstance();
    
    /**
     * Get the Firebase Authentication instance
     */
    public static FirebaseAuth getAuth() {
        return FirebaseAuth.getInstance();
    }
    
    /**
     * Get the Firestore Database instance
     */
    public static FirebaseFirestore getFirestore() {
        return FirebaseFirestore.getInstance();
    }
    
    /**
     * Check if a user is currently logged in
     */
    public static boolean isLoggedIn() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        return auth.getCurrentUser() != null;
    }
    
    /**
     * Get the current user's ID
     */
    public static String getCurrentUserId() {
        FirebaseUser user = mAuth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }
    
    /**
     * Interface for user type callback
     */
    public interface UserTypeCallback {
        void onUserTypeFound(String userType);
        void onError(Exception e);
    }
    
    /**
     * Enhanced method to check user role from all possible collections
     * This fixes issues with role checking by being more thorough
     */
    public static void getUserType(String userId, UserTypeCallback callback) {
        if (userId == null) {
            Log.e(TAG, "Cannot check user type: userId is null");
            if (callback != null) {
                callback.onError(new IllegalArgumentException("User ID cannot be null"));
            }
            return;
        }
        
        if (callback == null) {
            Log.e(TAG, "Cannot check user type: callback is null");
            return;
        }
        
        Log.d(TAG, "Checking user type for userId: " + userId);
        
        // Check caterers collection first
        db.collection(CATERERS_COLLECTION).document(userId)
            .get()
            .addOnSuccessListener(catererDoc -> {
                if (catererDoc != null && catererDoc.exists()) {
                    Log.d(TAG, "User found in caterers collection");
                    callback.onUserTypeFound("caterer");
                } else {
                    // Check customers collection if not found in caterers
                    db.collection(CUSTOMERS_COLLECTION).document(userId)
                        .get()
                        .addOnSuccessListener(customerDoc -> {
                            if (customerDoc != null && customerDoc.exists()) {
                                Log.d(TAG, "User found in customers collection");
                                callback.onUserTypeFound("customer");
                            } else {
                                Log.w(TAG, "User not found in either collection. Creating a default profile.");
                                // Fix for registration issue - create a default user profile if needed
                                FirebaseUser firebaseUser = getAuth().getCurrentUser();
                                if (firebaseUser != null) {
                                    // Create default customer profile
                                    createDefaultUserProfile(userId, firebaseUser.getEmail(), "customer", callback);
                                } else {
                                    Log.e(TAG, "User not found in database and not authenticated");
                                    callback.onError(new Exception("User profile not found"));
                                }
                            }
                        })
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "Error checking customer collection", e);
                            callback.onError(e);
                        });
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error checking caterer collection", e);
                callback.onError(e);
            });
    }
    
    /**
     * Create a default user profile if none exists
     * This helps fix issues where a user is authenticated but has no profile
     */
    private static void createDefaultUserProfile(String userId, String email, String role, UserTypeCallback callback) {
        Log.d(TAG, "Creating default " + role + " profile for user: " + userId);
        
        // Create basic user data
        java.util.Map<String, Object> userData = new java.util.HashMap<>();
        userData.put("id", userId);
        userData.put("email", email);
        userData.put("name", email.split("@")[0]); // Use part of email as name
        userData.put("role", role);
        
        // Determine collection based on role
        String collection = "caterer".equals(role) ? CATERERS_COLLECTION : CUSTOMERS_COLLECTION;
        
        // Save user data to Firestore
        getFirestore().collection(collection)
            .document(userId)
            .set(userData)
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Default user profile created successfully");
                callback.onUserTypeFound(role);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error creating default user profile", e);
                callback.onError(e);
            });
    }
    
    /**
     * Sign out the current user
     */
    public static void signOut() {
        getAuth().signOut();
    }
}
