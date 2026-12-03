
enum PolicyStatus
{
    DRAFT,
    ACTIVE,
    LAPSED,
    CANCELLED
}

// Abstract Parent Class
abstract class Policy
{
    private String policyNumber;
    private PolicyStatus status;

    // Constructor
    Policy(String policyNumber, PolicyStatus status)
    {
        setPolicyNumber(policyNumber);
        this.status = status;
    }

    // Encapsulation with validation
    public void setPolicyNumber(String policyNumber)
    {
        if (policyNumber == null || !policyNumber.matches("POL[0-9]{4}"))
        {
            throw new IllegalArgumentException(
                "Invalid Policy Number. Format: POL followed by 4 digits");
        }

        this.policyNumber = policyNumber;
    }

    public String getPolicyNumber()
    {
        return policyNumber;
    }

    public PolicyStatus getStatus()
    {
        return status;
    }

    public abstract double calculatePremium();

    public void displayDetails()
    {
        System.out.println("Policy Number : " + policyNumber);
        System.out.println("Status        : " + status);
        System.out.printf("Premium       : Rs. %.2f%n",
                          calculatePremium());
    }
}

// Motor Insurance
class MotorPolicy extends Policy
{
    private double vehicleValue;

    MotorPolicy(String number, PolicyStatus status, double vehicleValue)
    {
        super(number, status);
        this.vehicleValue = vehicleValue;
    }

    @Override
    public double calculatePremium()
    {
        return vehicleValue * 0.05;
    }
}

// Health Insurance
class HealthPolicy extends Policy
{
    private double coverageAmount;

    HealthPolicy(String number, PolicyStatus status, double coverageAmount)
    {
        super(number, status);
        this.coverageAmount = coverageAmount;
    }

    @Override
    public double calculatePremium()
    {
        return coverageAmount * 0.02;
    }
}

// Travel Insurance
class TravelPolicy extends Policy
{
    private int travelDays;

    TravelPolicy(String number, PolicyStatus status, int travelDays)
    {
        super(number, status);
        this.travelDays = travelDays;
    }

    @Override
    public double calculatePremium()
    {
        return travelDays * 100;
    }
}

// TASK 5: New Home Policy
class HomePolicy extends Policy
{
    private double propertyValue;

    HomePolicy(String number, PolicyStatus status, double propertyValue)
    {
        super(number, status);
        this.propertyValue = propertyValue;
    }

    @Override
    public double calculatePremium()
    {
        return propertyValue * 0.01;
    }
}

// Main Class
public class Main
{
    public static void main(String[] args)
    {
        System.out.println("==================================");
        System.out.println("   INSURANCE POLICY MANAGEMENT");
        System.out.println("==================================");

        // TASK 3: Array of 8 Policies
        Policy[] policies = new Policy[8];

        policies[0] = new MotorPolicy("POL1001",
                         PolicyStatus.ACTIVE, 500000);

        policies[1] = new HealthPolicy("POL1002",
                         PolicyStatus.ACTIVE, 300000);

        policies[2] = new TravelPolicy("POL1003",
                         PolicyStatus.DRAFT, 10);

        policies[3] = new MotorPolicy("POL1004",
                         PolicyStatus.ACTIVE, 800000);

        policies[4] = new HealthPolicy("POL1005",
                         PolicyStatus.LAPSED, 500000);

        policies[5] = new TravelPolicy("POL1006",
                         PolicyStatus.ACTIVE, 15);

        policies[6] = new MotorPolicy("POL1007",
                         PolicyStatus.CANCELLED, 600000);

        policies[7] = new HomePolicy("POL1008",
                         PolicyStatus.ACTIVE, 2000000);

        // Runtime Polymorphism
        System.out.println("\n--- POLICY DETAILS ---");

        double totalPremium = 0;

        for (Policy p : policies)
        {
            System.out.println("\n----------------------");
            p.displayDetails();

            totalPremium += p.calculatePremium();
        }

        System.out.printf("%nTotal Premium: Rs. %.2f%n",
                          totalPremium);

        // TASK 4: Two-Dimensional Array
        System.out.println("\n--- MONTHLY COLLECTION BY REGION ---");

        String[] regions = {"Chennai", "Madurai", "Coimbatore"};

        // Rows = Regions, Columns = Months
        int[][] monthlyCollection =
        {
            {50000, 60000, 70000},
            {40000, 45000, 50000},
            {55000, 65000, 75000}
        };

        int grandTotal = 0;

        for (int i = 0; i < monthlyCollection.length; i++)
        {
            int regionTotal = 0;

            System.out.print(regions[i] + " : ");

            for (int j = 0; j < monthlyCollection[i].length; j++)
            {
                System.out.print(monthlyCollection[i][j] + " ");

                regionTotal += monthlyCollection[i][j];
            }

            System.out.println("\nRegion Total: Rs. " + regionTotal);

            grandTotal += regionTotal;
        }

        System.out.println("Grand Total: Rs. " + grandTotal);

        // Jagged Array
        System.out.println("\n--- BRANCH COLLECTION ---");

        // Different regions have different numbers of branches
        int[][] branchCollection =
        {
            {10000, 15000, 20000},
            {12000, 18000},
            {14000, 16000, 19000, 21000}
        };

        int branchGrandTotal = 0;

        for (int i = 0; i < branchCollection.length; i++)
        {
            int regionTotal = 0;

            System.out.print(regions[i] + " Branches: ");

            for (int j = 0; j < branchCollection[i].length; j++)
            {
                System.out.print(branchCollection[i][j] + " ");

                regionTotal += branchCollection[i][j];
            }

            System.out.println("\nBranch Total: Rs. " + regionTotal);

            branchGrandTotal += regionTotal;
        }

        System.out.println("Total Branch Collection: Rs. "
                           + branchGrandTotal);

        System.out.println("\n==================================");
        System.out.println("       PROGRAM COMPLETED");
        System.out.println("==================================");
    }
}
