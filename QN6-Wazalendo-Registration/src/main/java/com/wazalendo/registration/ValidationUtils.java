package com.wazalendo.registration;

import java.util.ArrayList;
import java.util.List;

public class ValidationUtils {

    private ValidationUtils() {
       
    }

    public static List<String> validate(String memberId, String fullName, String nin,
                                         String phoneNumber, String depositText) {
        List<String> errors = new ArrayList<>();

        if (isBlank(memberId)) {
            errors.add("Member ID is required.");
        }

        if (isBlank(fullName)) {
            errors.add("Full Name is required.");
        }

        if (isBlank(nin)) {
            errors.add("National ID (NIN) is required.");
        } else if (nin.trim().length() != 14) {
            errors.add("National ID (NIN) must be exactly 14 characters (got "
                    + nin.trim().length() + ").");
        }

        if (isBlank(phoneNumber)) {
            errors.add("Phone Number is required.");
        } else if (!phoneNumber.trim().matches("\\d{10}")) {
            errors.add("Phone Number must be numeric and exactly 10 digits.");
        }

        if (isBlank(depositText)) {
            errors.add("Initial Deposit is required.");
        } else {
            try {
                double deposit = Double.parseDouble(depositText.trim());
                if (deposit <= 0) {
                    errors.add("Initial Deposit must be a positive number.");
                }
            } catch (NumberFormatException e) {
                errors.add("Initial Deposit must be a valid number (e.g. 50000 or 50000.00).");
            }
        }

        return errors;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
