package com.example.payments;

// Minimal executable-style test cases; no external test framework required.
public class RefundValidatorTest {
    public static void main(String[] args) {
        RefundValidator validator = new RefundValidator();
        Payment completed = new Payment("PAY-1001", 500.00, "COMPLETED");
        Payment pending = new Payment("PAY-1002", 300.00, "PENDING");

        check(validator.isValid(completed, 250.00), "valid partial refund");
        check(!validator.isValid(completed, 700.00), "refund exceeds payment");
        check(!validator.isValid(pending, 100.00), "payment is not completed");
        check(!validator.isValid(completed, 0.00), "zero refund");
        System.out.println("All RefundValidator checks passed.");
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError("Failed: " + description);
    }
}
