package com.pestcontrol.util;

//Class for input validation
public class Validation {
    // Validate email format
    public static boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        return email.matches(emailRegex);
    }
    // Validate phone number format
    public static boolean isValidPhoneNumber(String phone) {
        String phoneFormat = "^\\+?[0-9]{7,15}$";
        return phone.matches(phoneFormat);
    }
    //Ensure price is a valid non-negative number
    public static boolean isValidPrice(String priceText){
        try {
            double price = Double.parseDouble(priceText);
            return price >= 0;
        } 
        catch (NumberFormatException e) {
            return false;
        }
    }

    
}
