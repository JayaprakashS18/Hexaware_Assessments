
package com.hexaware.billing;

import java.util.Scanner;

public class UtilityBillingCalculator {

    static Scanner sc = new Scanner(System.in);

    // Task 1: Calculate electricity bill using four slabs
    static double calculateEnergyCharge(int units) {

        double charge = 0;

        if (units <= 100) {
            charge = units * 2;
        }
        else if (units <= 200) {
            charge = (100 * 2) + ((units - 100) * 3);
        }
        else if (units <= 400) {
            charge = (100 * 2) + (100 * 3)
                    + ((units - 200) * 5);
        }
        else {
            charge = (100 * 2) + (100 * 3)
                    + (200 * 5) + ((units - 400) * 7);
        }

        return charge;
    }

    // Task 2: Switch expression for consumer category
    static double getFixedCharge(String category) {

        return switch (category.toLowerCase()) {
            case "domestic" -> 100;
            case "commercial" -> 250;
            case "industrial" -> 500;
            default -> -1;
        };
    }

    // Task 3: Calculate surcharge and rebate
    static double calculateFinalBill(
            double energyCharge,
            double fixedCharge,
            boolean latePayment,
            boolean onlinePayment) {

        double subtotal = energyCharge + fixedCharge;

        double surcharge = 0;
        double rebate = 0;

        if (latePayment) {
            surcharge = subtotal * 0.05;
        }

        if (onlinePayment) {
            rebate = subtotal * 0.02;
        }

        // Operator precedence:
        // Multiplication and division happen before addition/subtraction.
        // Parentheses ensure surcharge and rebate are calculated
        // from the subtotal before producing the final bill.

        double finalBill = subtotal + surcharge - rebate;

        return finalBill;
    }

    // Task 4: Generate 12-month electricity statement
    static void generateStatement(String category) {

        int[] monthlyUnits = new int[12];

        System.out.println("\n========== 12 MONTH STATEMENT ==========");

        for (int i = 0; i < 12; i++) {

            System.out.print("Enter units for month " + (i + 1) + ": ");

            monthlyUnits[i] = sc.nextInt();

            if (monthlyUnits[i] < 0) {
                System.out.println("Invalid units. Enter again.");
                i--;
            }
        }

        double fixedCharge = getFixedCharge(category);

        double annualTotal = 0;

        System.out.println("\n------------------------------------------------");
        System.out.printf("%-10s %-12s %-15s %-12s%n",
                "Month", "Units", "Energy Charge", "Total Bill");
        System.out.println("------------------------------------------------");

        for (int i = 0; i < 12; i++) {

            double energy = calculateEnergyCharge(monthlyUnits[i]);

            // Ask payment details for each month
            System.out.print("\nWas month " + (i + 1)
                    + " payment late? (true/false): ");
            boolean late = sc.nextBoolean();

            System.out.print("Was month " + (i + 1)
                    + " payment online? (true/false): ");
            boolean online = sc.nextBoolean();

            double bill = calculateFinalBill(
                    energy, fixedCharge, late, online);

            annualTotal += bill;

            System.out.printf("%-10d %-12d ₹%-14.2f ₹%-11.2f%n",
                    (i + 1), monthlyUnits[i], energy, bill);
        }

        System.out.println("------------------------------------------------");
        System.out.printf("Annual Total Bill: ₹%.2f%n", annualTotal);
        System.out.println("------------------------------------------------");
    }

    // Task 4: Read meter readings until user enters 0
    static void readMeterReadings() {

        int reading;

        System.out.println("\n========== METER READING ==========");

        do {
            System.out.print("Enter meter reading (0 to stop): ");

            reading = sc.nextInt();

            if (reading > 0) {
                System.out.println("Meter reading recorded: " + reading);
            }
            else if (reading < 0) {
                System.out.println("Invalid negative reading!");
            }

        } while (reading != 0);

        System.out.println("Meter reading process completed.");
    }

    // Task 5: Demonstrate primitive casting issues
    static void demonstrateCasting() {

        System.out.println("\n========== TYPE CASTING DEMONSTRATION ==========");

        // 1. Integer division
        int a = 10;
        int b = 3;

        int result1 = a / b;

        System.out.println("Integer division: " + result1);

        // Correct handling
        double result2 = (double) a / b;

        System.out.println("Correct division: " + result2);

        // 2. Integer overflow
        int maxValue = Integer.MAX_VALUE;

        System.out.println("Maximum integer: " + maxValue);

        int overflow = maxValue + 1;

        System.out.println("After overflow: " + overflow);

        // Correct handling using long
        long correctValue = (long) maxValue + 1;

        System.out.println("Correct overflow handling: "
                + correctValue);

        // 3. Double to integer conversion
        double amount = 456.78;

        int convertedAmount = (int) amount;

        System.out.println("Double value: " + amount);

        System.out.println("After double to int: "
                + convertedAmount);

        // Correct handling when rounding is required
        int roundedAmount = (int) Math.round(amount);

        System.out.println("Rounded amount: " + roundedAmount);
    }

    // Main method
    public static void main(String[] args) {

        System.out.println("======================================");
        System.out.println("     ELECTRICITY BILLING SYSTEM");
        System.out.println("======================================");

        System.out.print("Enter customer name: ");
        String name = sc.nextLine();

        System.out.println("\nConsumer Categories:");
        System.out.println("1. Domestic");
        System.out.println("2. Commercial");
        System.out.println("3. Industrial");

        System.out.print("Enter category: ");
        String category = sc.nextLine();

        double fixedCharge = getFixedCharge(category);

        if (fixedCharge == -1) {
            System.out.println("Invalid consumer category!");
            sc.close();
            return;
        }

        System.out.println("\nCustomer Name: " + name);
        System.out.println("Consumer Category: " + category);
        System.out.println("Fixed Charge: ₹" + fixedCharge);

        // Generate monthly statement
        generateStatement(category);

        // Read meter readings until 0
        readMeterReadings();

        // Demonstrate primitive casting
        demonstrateCasting();

        System.out.println("\n======================================");
        System.out.println("       PROGRAM COMPLETED");
        System.out.println("======================================");

        sc.close();
    }
}
