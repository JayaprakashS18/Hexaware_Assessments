
import java.util.*;
import java.util.function.*;

public class DiscountEngine {

    // 1. Custom Functional Interface
    @FunctionalInterface
    interface DiscountRule {

        double apply(double fee);

        default void displayRule(String name) {
            System.out.println("Applying: " + name);
        }
    }

    // Student class
    static class Student {
        String name;

        Student(String name) {
            this.name = name;
        }

        void display() {
            System.out.println("Student: " + name);
        }
    }

    // Bound method reference example
    static class FeeFormatter {
        String format(double fee) {
            return String.format("Final Fee: Rs. %.2f", fee);
        }
    }

    // Static method reference example
    static String cleanName(String name) {
        return name.trim();
    }

    // Optional example
    static Optional<Student> findStudentById(int id) {

        if (id == 101) {
            return Optional.of(new Student("Arun"));
        }

        return Optional.empty();
    }

    // Procedural approach (Before refactoring)
    static double calculateOldFee(double fee) {

        if (fee > 0) {
            fee = fee - 500;  // Early bird
            fee = fee - 300;  // Sibling
            fee = fee * 0.80; // Scholarship
        }

        return fee;
    }

    public static void main(String[] args) {

        // TASK 1: Create three discount rules

        DiscountRule earlyBird = fee -> fee - 500;

        DiscountRule sibling = fee -> fee - 300;

        DiscountRule scholarship = fee -> fee * 0.80;

        double originalFee = 10000;

        earlyBird.displayRule("Early Bird Discount");
        sibling.displayRule("Sibling Discount");
        scholarship.displayRule("Scholarship Discount");

        // TASK 2: Chain discounts using Function

        Function<Double, Double> early =
                fee -> earlyBird.apply(fee);

        Function<Double, Double> siblingDiscount =
                fee -> sibling.apply(fee);

        Function<Double, Double> scholarshipDiscount =
                fee -> scholarship.apply(fee);

        // andThen: Execute from left to right
        double result1 = early
                .andThen(siblingDiscount)
                .andThen(scholarshipDiscount)
                .apply(originalFee);

        System.out.println("\nUsing andThen: " + result1);

        // compose: Execute the inner function first
        double result2 = scholarshipDiscount
                .compose(siblingDiscount)
                .compose(early)
                .apply(originalFee);

        System.out.println("Using compose: " + result2);

        // TASK 3: Refactoring comparison

        double oldResult = calculateOldFee(originalFee);

        System.out.println("\nOld Procedural Result: " + oldResult);

        Function<Double, Double> newCalculation =
                early.andThen(siblingDiscount)
                     .andThen(scholarshipDiscount);

        double newResult = newCalculation.apply(originalFee);

        System.out.println("New Functional Result: " + newResult);

        // Optional usage
        Student student = findStudentById(101)
                .orElse(new Student("Unknown"));

        student.display();

        // TASK 4: Four types of Method References

        // 1. Static method reference
        Function<String, String> staticRef =
                DiscountEngine::cleanName;

        System.out.println("\nStatic: " +
                staticRef.apply("  Arun  "));

        // 2. Bound instance method reference
        FeeFormatter formatter = new FeeFormatter();

        Function<Double, String> boundRef =
                formatter::format;

        System.out.println("Bound: " +
                boundRef.apply(7360.0));

        // 3. Unbound instance method reference
        Function<String, String> unboundRef =
                String::toUpperCase;

        System.out.println("Unbound: " +
                unboundRef.apply("arun"));

        // 4. Constructor reference
        Function<String, Student> constructorRef =
                Student::new;

        Student newStudent = constructorRef.apply("Kumar");

        newStudent.display();

        // TASK 5: Correct Optional usage

        Optional<Student> optionalStudent =
                findStudentById(101);

        // map()
        String studentName = optionalStudent
                .map(s -> s.name)
                .orElse("Not Found");

        System.out.println("\nUsing map: " + studentName);

        // orElse()
        Student defaultStudent = findStudentById(102)
                .orElse(new Student("Default Student"));

        defaultStudent.display();

        // orElseThrow()
        try {
            Student foundStudent = findStudentById(102)
                    .orElseThrow(() ->
                            new RuntimeException("Student not found"));

            foundStudent.display();

        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }

    }
}
