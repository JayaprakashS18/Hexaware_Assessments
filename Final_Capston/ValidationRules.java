package com.telehealth.validation;

import com.telehealth.exception.ValidationException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

public final class ValidationRules {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final Pattern PHONE = Pattern.compile("^\\d{10,15}$");
    private ValidationRules() {}

    public static void required(String value, String label) {
        if (value == null || value.trim().isEmpty()) throw new ValidationException(label+" is required.");
    }
    public static void phone(String phone) {
        required(phone,"Phone");
        if (!PHONE.matcher(phone).matches()) throw new ValidationException("Phone must contain 10 to 15 digits.");
    }
    public static void email(String email) {
        if (email != null && !email.isBlank() && !EMAIL.matcher(email).matches())
            throw new ValidationException("Invalid email address.");
    }
    public static void positive(BigDecimal value, String label) {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) throw new ValidationException(label+" must be zero or positive.");
    }
    public static void patient(LocalDate dob, String gender) {
        if (dob == null || dob.isAfter(LocalDate.now())) throw new ValidationException("Date of birth is invalid.");
        if (!List.of("Male","Female","Other").contains(gender)) throw new ValidationException("Gender must be Male, Female or Other.");
    }
    public static void doctor(int experience,BigDecimal fee,List<Integer> specialityIds) {
        if (experience < 0) throw new ValidationException("Experience years cannot be negative.");
        positive(fee,"Consultation fee");
        if (specialityIds == null || specialityIds.isEmpty()) throw new ValidationException("Select at least one speciality.");
    }
    public static void durationDays(int days) {
        if (days <= 0) throw new ValidationException("Medicine duration must be greater than zero.");
    }
}
