package com.example.catring.util;

import android.util.Log;

import com.example.catring.model.Caterer;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.HashMap;
import java.util.Map;

/**
 * Helper class for Firebase Firestore operations
 */
public class DatabaseHelper {
    private static final String TAG = "DatabaseHelper";
    
    // Collection constants (using FirebaseUtil constants)
    public static final String USERS_COLLECTION = FirebaseUtil.USERS_COLLECTION;
    public static final String CATERERS_COLLECTION = FirebaseUtil.CATERERS_COLLECTION;
    public static final String CUSTOMERS_COLLECTION = FirebaseUtil.CUSTOMERS_COLLECTION;
    public static final String MENU_ITEMS_COLLECTION = FirebaseUtil.MENU_ITEMS_COLLECTION;
    public static final String ORDERS_COLLECTION = FirebaseUtil.ORDERS_COLLECTION;
    
    /**
     * Get the Firestore Database instance
     */
    public static FirebaseFirestore getFirestore() {
        return FirebaseFirestore.getInstance();
    }
    
    /**
     * Initialize the database with sample data
     */
    public static void initializeDatabase() {
        // Check if data already exists
        getFirestore().collection(CATERERS_COLLECTION).get()
            .addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult().isEmpty()) {
                    Log.d(TAG, "No caterers found, adding sample data");
                    addSampleCaterers();
                } else {
                    Log.d(TAG, "Database already contains data");
                }
            });
    }
    
    /**
     * Add sample caterers to the database
     */
    private static void addSampleCaterers() {
        FirebaseFirestore db = getFirestore();
        WriteBatch batch = db.batch();
        
        // Create sample caterers
        Caterer[] caterers = {
            new Caterer("caterer1", "Tasty Delights Catering", "mixed", "Specializing in a variety of cuisines for all occasions."),
            new Caterer("caterer2", "Green Garden Catering", "veg", "Premium vegetarian catering service with focus on fresh ingredients."),
            new Caterer("caterer3", "Royal Feast Caterers", "non_veg", "Expert in non-vegetarian specialties including BBQ and seafood."),
            new Caterer("caterer4", "Perfect Platter", "mixed", "Customizable menu options for events of all sizes."),
            new Caterer("caterer5", "Spice Route Caterers", "mixed", "Authentic Indian cuisine with a modern twist.")
        };
        
        // Add each caterer to the database
        for (Caterer caterer : caterers) {
            String id = caterer.getId();
            
            // Add to caterers collection
            DocumentReference catererRef = db.collection(CATERERS_COLLECTION).document(id);
            batch.set(catererRef, caterer);
            
            // Also add to users collection
            Map<String, Object> userData = new HashMap<>();
            userData.put("id", id);
            userData.put("name", caterer.getName());
            userData.put("email", id + "@example.com");
            userData.put("role", "caterer");
            
            DocumentReference userRef = db.collection(USERS_COLLECTION).document(id);
            batch.set(userRef, userData);
        }
        
        // Commit the batch
        batch.commit()
            .addOnSuccessListener(aVoid -> Log.d(TAG, "Sample caterers added successfully"))
            .addOnFailureListener(e -> Log.e(TAG, "Error adding sample data", e));
    }
}
