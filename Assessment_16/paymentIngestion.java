import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PaymentIngestion {

    // Parent exception for payment-related problems
    static class PaymentException extends Exception {
        public PaymentException(String message) {
            super(message);
        }

        public PaymentException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    static class ValidationException extends PaymentException {
        public ValidationException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    static class ReconciliationException extends PaymentException {
        public ReconciliationException(String message) {
            super(message);
        }
    }

    // Custom checked exception
    static class InvalidAmountException extends ValidationException {
        public InvalidAmountException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    static class Payment {
        private final String id;
        private final String customer;
        private final double amount;
        private final String mode;

        Payment(String id, String customer, double amount, String mode) {
            this.id = id;
            this.customer = customer;
            this.amount = amount;
            this.mode = mode;
        }

        public String getId() { return id; }
        public String getCustomer() { return customer; }
        public double getAmount() { return amount; }
        public String getMode() { return mode; }
    }

    static class PaymentFailure {
        private final String paymentId;
        private final String errorType;
        private final String message;

        PaymentFailure(String paymentId, String errorType, String message) {
            this.paymentId = paymentId;
            this.errorType = errorType;
            this.message = message;
        }

        public String getPaymentId() { return paymentId; }
        public String getErrorType() { return errorType; }
        public String getMessage() { return message; }
    }

    // AutoCloseable audit writer
    static class AuditWriter implements AutoCloseable {
        private final BufferedWriter writer;

        AuditWriter(String fileName) throws IOException {
            writer = new BufferedWriter(new FileWriter(fileName));
            writer.write("PAYMENT AUDIT LOG");
            writer.newLine();
        }

        public void log(String message) throws IOException {
            writer.write(message);
            writer.newLine();
        }

        @Override
        public void close() throws IOException {
            writer.write("AuditWriter closing.");
            writer.newLine();
            writer.close();
            System.out.println("1. AuditWriter closed");
        }
    }

    private static double parseAmount(String value) {
        // NumberFormatException is intentionally allowed to reach the caller.
        return Double.parseDouble(value);
    }

    // Placeholder for a later reconciliation rule. Declaring the parent
    // exception makes the complete catch hierarchy demonstrable.
    private static void checkReconciliation() throws PaymentException {
        // Example: compare payment details with the settlement system.
    }

    private static void validateAmount(double amount)
            throws InvalidAmountException {
        if (amount <= 0) {
            // Demonstrates exception chaining: the original cause is retained.
            IllegalArgumentException cause =
                    new IllegalArgumentException("Amount must be greater than zero");
            throw new InvalidAmountException("Invalid payment amount: " + amount, cause);
        }
    }

    public static void main(String[] args) {
        String inputFile = args.length > 0 ? args[0] : "payments.csv";
        String outputFolder = args.length > 1 ? args[1] : "output";

        List<Payment> validPayments = new ArrayList<>();
        List<PaymentFailure> failures = new ArrayList<>();

        try {
            // Resources close in reverse order:
            // AuditWriter closes first, then BufferedReader.
            try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
                 AuditWriter audit = new AuditWriter(outputFolder + "/audit.txt")) {

                String line;
                boolean header = true;

                while ((line = reader.readLine()) != null) {
                    if (header) {
                        header = false;
                        continue;
                    }

                    String[] fields = line.split(",", -1);

                    if (fields.length != 4) {
                        failures.add(new PaymentFailure(
                                "UNKNOWN", "MalformedRowException",
                                "Expected 4 columns but found " + fields.length));
                        audit.log("FAILED | UNKNOWN | Malformed row");
                        continue;
                    }

                    String id = fields[0].trim();
                    String customer = fields[1].trim();
                    String amountText = fields[2].trim();
                    String mode = fields[3].trim();

                    try {
                        double amount = parseAmount(amountText);
                        validateAmount(amount);
                        checkReconciliation();

                        validPayments.add(new Payment(id, customer, amount, mode));
                        audit.log("SUCCESS | " + id + " | " + amount + " | " + mode);

                    } catch (NumberFormatException e) {
                        failures.add(new PaymentFailure(
                                id, "NumberFormatException", e.getMessage()));
                        audit.log("FAILED | " + id + " | Invalid numeric amount");

                    } catch (InvalidAmountException e) {
                        failures.add(new PaymentFailure(
                                id, "InvalidAmountException", e.getMessage()));
                        audit.log("FAILED | " + id + " | " + e.getMessage());

                        // Display the original chained cause.
                        System.out.println("Cause for " + id + ": "
                                + e.getCause().getMessage());

                    } catch (ValidationException e) {
                        failures.add(new PaymentFailure(
                                id, "ValidationException", e.getMessage()));
                        audit.log("FAILED | " + id + " | " + e.getMessage());

                    } catch (ReconciliationException e) {
                        failures.add(new PaymentFailure(
                                id, "ReconciliationException", e.getMessage()));
                        audit.log("FAILED | " + id + " | " + e.getMessage());

                    } catch (PaymentException e) {
                        // Parent exception must come after its child exceptions.
                        failures.add(new PaymentFailure(
                                id, "PaymentException", e.getMessage()));
                        audit.log("FAILED | " + id + " | " + e.getMessage());
                    }
                }
            }

            // Both resources have closed before this message.
            System.out.println("2. BufferedReader closed");
            System.out.println("File reading completed.");

            // Count failures by exception/error type using groupingBy.
            Map<String, Long> failureCounts = failures.stream()
                    .collect(Collectors.groupingBy(
                            PaymentFailure::getErrorType,
                            Collectors.counting()));

            // Calculate total amount for each payment mode.
            Map<String, Double> totalsByMode = validPayments.stream()
                    .collect(Collectors.groupingBy(
                            Payment::getMode,
                            Collectors.summingDouble(Payment::getAmount)));

            writeSummary(outputFolder + "/error_summary.txt",
                    validPayments, failures, failureCounts, totalsByMode);

            System.out.println("\n========== PAYMENT SUMMARY ==========");
            System.out.println("Rows processed: " + (validPayments.size() + failures.size()));
            System.out.println("Successful payments: " + validPayments.size());
            System.out.println("Failed payments: " + failures.size());

            System.out.println("\nFailures by error type:");
            failureCounts.forEach((type, count) ->
                    System.out.println(type + " = " + count));

            System.out.println("\nTotal amount by payment mode:");
            totalsByMode.forEach((mode, total) ->
                    System.out.printf("%s = %.2f%n", mode, total));

        } catch (IOException e) {
            System.err.println("File operation failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void writeSummary(
            String fileName,
            List<Payment> payments,
            List<PaymentFailure> failures,
            Map<String, Long> failureCounts,
            Map<String, Double> totalsByMode) throws IOException {

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("PAYMENT ERROR SUMMARY");
            writer.newLine();
            writer.write("=====================");
            writer.newLine();
            writer.write("Successful payments: " + payments.size());
            writer.newLine();
            writer.write("Failed payments: " + failures.size());
            writer.newLine();

            writer.newLine();
            writer.write("FAILURES BY ERROR TYPE");
            writer.newLine();
            failureCounts.forEach((type, count) -> {
                try {
                    writer.write(type + " = " + count);
                    writer.newLine();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });

            writer.newLine();
            writer.write("TOTAL AMOUNT BY PAYMENT MODE");
            writer.newLine();
            totalsByMode.forEach((mode, total) -> {
                try {
                    writer.write(mode + " = " + String.format("%.2f", total));
                    writer.newLine();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });

            writer.newLine();
            writer.write("INVALID ROW DETAILS");
            writer.newLine();
            for (PaymentFailure failure : failures) {
                writer.write(failure.getPaymentId() + " | "
                        + failure.getErrorType() + " | " + failure.getMessage());
                writer.newLine();
            }
        }
    }
}
