package com.example.catring.util;

import android.util.Patterns;

public class ValidationUtil {
    
    /**
     * Validates if a name is acceptable
     */
    public static boolean isValidName(String name) {
        return name != null && name.trim().length() >= 2;
    }
    
    /**
     * Validates if an email is correctly formatted
     */
    public static boolean isValidEmail(String email) {
        return email != null && !email.isEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
    
    /**
     * Validates if a password meets minimum requirements
     */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }
    
    /**
     * Validates if a price is valid (positive number)
     */
    public static boolean isValidPrice(String priceStr) {
        try {
            double price = Double.parseDouble(priceStr);
            return price > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * Validates if the number of people is valid (positive integer)
     */
    public static boolean isValidNumberOfPeople(String numPeopleStr) {
        try {
            int numPeople = Integer.parseInt(numPeopleStr);
            return numPeople > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * Validates if a phone number is valid (10 digits)
     */
    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("\\d{10}");
    }
}
