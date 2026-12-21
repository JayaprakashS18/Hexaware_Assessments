package com.travelmate.entity;

import com.travelmate.exception.PassportValidationException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Customer {
    private int customerID;
    private String firstName;
    private String lastName;
    private String email;
    private String passportNumber;
    private final List<Booking> itinerary = new ArrayList<>();

    public Customer() {}
    public Customer(int customerID, String firstName, String lastName, String email, String passportNumber) {
        this.customerID = customerID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.passportNumber = passportNumber;
    }

    public int getCustomerID() { return customerID; }
    public void setCustomerID(int customerID) { this.customerID = customerID; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassportNumber() { return passportNumber; }
    public void setPassportNumber(String passportNumber) { this.passportNumber = passportNumber; }
    public String getFullName() { return (firstName + " " + lastName).trim(); }

    public void addBooking(Booking booking) {
        if (booking == null) throw new IllegalArgumentException("Booking cannot be null.");
        itinerary.add(booking);
    }

    public List<Booking> getFullItinerary() { return Collections.unmodifiableList(itinerary); }

    public void validatePassport() throws PassportValidationException {
        if (passportNumber == null || passportNumber.trim().isEmpty()) {
            throw new PassportValidationException("Passport number is required.");
        }
        if (!passportNumber.matches("[A-Za-z0-9]{6,30}")) {
            throw new PassportValidationException("Passport number must contain 6 to 30 alphanumeric characters.");
        }
    }
}
