package com.travelmate.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public final class ConsoleFormatter {
    private ConsoleFormatter() {}

    public static void heading(String title) {
        System.out.println("========================================================");
        System.out.printf("%32s%n", title.toUpperCase());
        System.out.println("========================================================");
        System.out.println();
    }

    public static void footer() {
        System.out.println("--------------------------------------------------------");
    }

    public static void success(String message) { System.out.println("[SUCCESS] " + message); }
    public static void warning(String message) { System.out.println("[WARNING] " + message); }
    public static void error(String message) { System.out.println("[ERROR] " + message); }

    public static String money(BigDecimal amount) {
        return "Rs. " + (amount == null ? "0.00" : amount.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString());
    }

    public static String date(LocalDate date) {
        return date == null ? "-" : date.format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    public static String dateTime(LocalDateTime dateTime) {
        return dateTime == null ? "-" : dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public static void printRecord(Map<String,Object> record) {
        if (record == null || record.isEmpty()) {
            System.out.println("No matching record found.");
            return;
        }
        record.forEach((key,value) -> {
            String label=switch(key) {
                case "CustomerID" -> "Customer ID";
                case "FirstName" -> "First Name";
                case "LastName" -> "Last Name";
                case "PassportNumber" -> "Passport Number";
                case "FlightID" -> "Flight ID";
                case "FlightNumber" -> "Flight Number";
                case "DepartureTime" -> "Departure Time";
                case "SeatsAvailable" -> "Available Seats";
                case "Price" -> "Price";
                case "HotelID" -> "Hotel ID";
                case "HotelName" -> "Hotel Name";
                case "RoomsAvailable" -> "Available Rooms";
                case "PricePerNight" -> "Price Per Night";
                case "TourID" -> "Tour ID";
                case "TourName" -> "Tour Name";
                case "SlotsAvailable" -> "Available Slots";
                case "BookingID" -> "Booking ID";
                case "BookingDate" -> "Booking Date";
                case "BookingType" -> "Booking Type";
                case "ReferenceID" -> "Reference ID";
                case "TotalAmount" -> "Total Amount";
                case "PaymentID" -> "Payment ID";
                case "AmountPaid" -> "Amount Paid";
                case "PaymentDate" -> "Payment Date";
                default -> key;
            };
            String displayed;
            if (value == null) displayed="-";
            else if (value instanceof BigDecimal amount &&
                    ("Price".equals(key)||"PricePerNight".equals(key)||"TotalAmount".equals(key)||"AmountPaid".equals(key)))
                displayed=money(amount);
            else if (value instanceof LocalDateTime dateTime) displayed=dateTime(dateTime);
            else if (value instanceof java.sql.Timestamp timestamp) displayed=dateTime(timestamp.toLocalDateTime());
            else if (value instanceof java.sql.Date sqlDate) displayed=date(sqlDate.toLocalDate());
            else if (value instanceof LocalDate date) displayed=date(date);
            else displayed=value.toString();
            System.out.printf("%-20s: %s%n",label,displayed);
        });
        footer();
    }
}
