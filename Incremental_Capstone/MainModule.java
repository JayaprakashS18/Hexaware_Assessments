package com.travelmate.main;

import com.travelmate.dao.*;
import com.travelmate.util.DBConnection;
import com.travelmate.util.ReportGenerator;
import com.travelmate.util.ConcurrencyDemo;
import com.travelmate.util.ConsoleFormatter;
import com.travelmate.exception.*;
import com.travelmate.entity.Flight;
import com.travelmate.entity.Hotel;
import com.travelmate.entity.Tour;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;

public class MainModule {
    private static final Scanner SC = new Scanner(System.in);
    private static final Map<Integer, CrudService> SERVICES = Map.of(
        1, new CustomerService(), 2, new FlightService(), 3, new HotelService(),
        4, new TourService(), 5, new BookingService(), 6, new PaymentService()
    );
    private static final Map<Integer, String> NAMES = Map.of(
        1, "CUSTOMERS", 2, "FLIGHTS", 3, "HOTELS", 4, "TOURS", 5, "BOOKINGS", 6, "PAYMENTS"
    );
    private static final Map<Integer, List<String>> FIELDS = Map.of(
        1, List.of("FirstName","LastName","Email","PassportNumber"),
        2, List.of("FlightNumber","Origin","Destination","DepartureTime","SeatsAvailable","Price"),
        3, List.of("HotelName","City","RoomsAvailable","PricePerNight"),
        4, List.of("TourName","City","SlotsAvailable","Price"),
        5, List.of("CustomerID","BookingDate","BookingType","ReferenceID","Status","TotalAmount"),
        6, List.of("BookingID","AmountPaid","PaymentDate","Method")
    );

    public static void main(String[] args) {
        ConsoleFormatter.heading("TravelMate - Travel Booking System");
        try {
            if (DBConnection.getConnection().isValid(3))
                ConsoleFormatter.success("Database connection established.");
            else
                ConsoleFormatter.error("Database connection could not be verified.");
            runMenu();
        } catch (SQLException e) {
            ConsoleFormatter.error("Cannot connect to MySQL. Verify MySQL is running and db.properties is configured.");
        } finally {
            DBConnection.closeConnection();
            SC.close();
        }
    }

    private static void runMenu() {
        boolean running = true;
        while (running) {
            ConsoleFormatter.heading("Main Menu");
            System.out.println("1. Customer Operations");
            System.out.println("2. Flight Operations");
            System.out.println("3. Hotel Operations");
            System.out.println("4. Tour Operations");
            System.out.println("5. Booking Operations");
            System.out.println("6. Payment Operations");
            System.out.println("7. Reports");
            System.out.println("8. Concurrency Demonstrations");
            System.out.println("9. Domain Operations");
            System.out.println("0. Exit");
            ConsoleFormatter.footer();
            int choice = readInt("Choose option: ");
            try {
                if (choice >= 1 && choice <= 6) crudMenu(choice);
                else if (choice == 7) reportMenu();
                else if (choice == 8) concurrencyDemo();
                else if (choice == 9) domainOperationsMenu();
                else if (choice == 0) running = false;
                else System.out.println("Invalid option. Choose 0 to 9.");
            } catch (InventoryUnavailableException | InvalidBookingDateException |
                     BookingCancellationException | RefundCalculationException |
                     BookingNotFoundException | PaymentMismatchException e) {
                ConsoleFormatter.error(e.getMessage());
            } catch (SQLException | IllegalArgumentException e) {
                displaySqlOrInputError(e);
            } catch (Exception e) {
                ConsoleFormatter.error("An unexpected error occurred. The operation was not completed.");
            }
        }
        System.out.println("Thank you for using TravelMate.");
    }

    private static void crudMenu(int type) throws SQLException {
        CrudService service = SERVICES.get(type);
        String name = NAMES.get(type);
        boolean back = false;
        while (!back) {
            ConsoleFormatter.heading(name);
            System.out.println("1. View All");
            System.out.println("2. Find by ID");
            System.out.println("3. Add");
            System.out.println("4. Update");
            System.out.println("5. Delete");
            System.out.println("0. Back");
            ConsoleFormatter.footer();
            int option = readInt("Select operation: ");
            switch (option) {
                case 1 -> printRows(service.getAll());
                case 2 -> printRow(service.getById(readInt("Enter ID: ")));
                case 3 -> {
                    int id = service.add(readValues(type, false));
                    ConsoleFormatter.success(entityName(type)+" record added successfully.");
                    if (id > 0) System.out.println("Generated "+entityName(type)+" ID: " + id);
                }
                case 4 -> {
                    int id = readInt("Enter ID to update: ");
                    boolean updated = service.update(id, readValues(type, true));
                    if (updated) ConsoleFormatter.success(entityName(type)+" record updated successfully.");
                    else ConsoleFormatter.warning(entityName(type)+" with ID "+id+" was not found.");
                }
                case 5 -> {
                    int id = readInt("Enter ID to delete: ");
                    if (service.delete(id)) ConsoleFormatter.success(entityName(type)+" record deleted successfully.");
                    else ConsoleFormatter.warning(entityName(type)+" with ID "+id+" was not found.");
                }
                case 0 -> back = true;
                default -> System.out.println("Invalid operation.");
            }
        }
    }

    private static Map<String, Object> readValues(int type, boolean update) {
        Map<String, Object> values = new LinkedHashMap<>();
        for (String field : FIELDS.get(type)) {
            String value = readLine(field + ": ");
            if (value.isBlank()) throw new IllegalArgumentException(field + " cannot be empty.");
            values.put(field, convert(field, value));
        }
        return values;
    }

    private static Object convert(String field, String value) {
        try {
            if (field.equals("CustomerID") || field.equals("ReferenceID") ||
                field.equals("BookingID") || field.equals("SeatsAvailable") ||
                field.equals("RoomsAvailable") || field.equals("SlotsAvailable")) return Integer.parseInt(value);
            if (field.equals("Price") || field.equals("PricePerNight") ||
                field.equals("TotalAmount") || field.equals("AmountPaid")) return new BigDecimal(value);
            if (field.equals("BookingDate") || field.equals("PaymentDate")) return java.sql.Date.valueOf(LocalDate.parse(value));
            if (field.equals("DepartureTime")) return java.sql.Timestamp.valueOf(value.replace("T", " "));
            return value;
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid value for " + field + ". Check its required format.", e);
        }
    }

    private static void reportMenu() throws SQLException {
        ConsoleFormatter.heading("Reports");
        System.out.println("1. Most popular flight destinations");
        System.out.println("2. Monthly booking revenue");
        System.out.println("3. Low inventory alerts (threshold 5)");
        System.out.println("4. Top spending customers");
        System.out.println("5. Cancellation rate by type");
        System.out.println("6. Upcoming itinerary by customer");
        int choice = readInt("Choose report: ");
        ReportGenerator reports = new ReportGenerator();
        List<com.travelmate.entity.Booking> bookings = new BookingService().getAllBookings();
        switch (choice) {
           case 1 -> {
                Map<String,Long> result=reports.getMostPopularDestinations(bookings,new FlightService().getAllFlights(),5);
                ConsoleFormatter.heading("Most Popular Flight Destinations");
                if(result.isEmpty()) ConsoleFormatter.warning("No flight booking data is available.");
                else { System.out.printf("%-25s %s%n","Destination","Total Bookings"); ConsoleFormatter.footer();
                    result.forEach((d,c)->System.out.printf("%-25s %d%n",d,c)); }
            }
            case 2 -> {
                Map<String,BigDecimal> result=reports.getMonthlyBookingRevenue(bookings);
                ConsoleFormatter.heading("Monthly Booking Revenue");
                if(result.isEmpty()) ConsoleFormatter.warning("No monthly booking revenue is available.");
                else { System.out.printf("%-12s %s%n","Month","Revenue (INR)"); ConsoleFormatter.footer();
                    result.forEach((m,a)->System.out.printf("%-12s %s%n",m,ConsoleFormatter.money(a))); }
            }
            case 3 -> {
                List<String> result=reports.getLowInventoryAlerts(new FlightService().getAllFlights(),
                    new HotelService().getAllHotels(),new TourService().getAllTours(),5);
                ConsoleFormatter.heading("Low Inventory Alerts");
                if(result.isEmpty()) ConsoleFormatter.success("No inventory items are below the threshold of 5.");
                else result.forEach(a->ConsoleFormatter.warning(a));
            }
            case 4 -> {
                List<Map.Entry<com.travelmate.entity.Customer,BigDecimal>> result=
                    reports.getTopSpendingCustomers(bookings,new CustomerService().getAllCustomers(),5);
                ConsoleFormatter.heading("Top Spending Customers");
                if(result.isEmpty()) ConsoleFormatter.warning("No customer spending data is available.");
                else { System.out.printf("%-12s %-25s %s%n","Customer ID","Customer Name","Total Spending");
                    ConsoleFormatter.footer(); result.forEach(e->System.out.printf("%-12d %-25s %s%n",
                        e.getKey().getCustomerID(),e.getKey().getFullName(),ConsoleFormatter.money(e.getValue()))); }
            }
            case 5 -> {
                Map<String,Double> result=reports.getCancellationRateByType(bookings);
                ConsoleFormatter.heading("Cancellation Rate by Type");
                if(result.isEmpty()) ConsoleFormatter.warning("No booking data is available.");
                else { System.out.printf("%-15s %-15s %-15s %s%n","Booking Type","Total","Cancelled","Cancellation %");
                    ConsoleFormatter.footer();
                    for(Map.Entry<String,Double> e:result.entrySet()) {
                        long total=bookings.stream().filter(b->e.getKey().equalsIgnoreCase(b.getBookingType()==null?"UNKNOWN":b.getBookingType())).count();
                        long cancelled=bookings.stream().filter(b->e.getKey().equalsIgnoreCase(b.getBookingType()==null?"UNKNOWN":b.getBookingType()))
                            .filter(b->"Cancelled".equalsIgnoreCase(b.getStatus())).count();
                        System.out.printf("%-15s %-15d %-15d %.2f%%%n",e.getKey(),total,cancelled,e.getValue());
                    }
                }
            }
            case 6 -> {
                int customerId=readInt("Enter customer ID: ");
                com.travelmate.entity.Customer customer=new CustomerService().getCustomerById(customerId);
                if(customer==null) ConsoleFormatter.warning("Customer with ID "+customerId+" was not found.");
                else {
                    ConsoleFormatter.heading("Customer Itinerary");
                    System.out.printf("Customer: %s (ID %d)%n",customer.getFullName(),customer.getCustomerID());
                    ConsoleFormatter.footer();
                    List<com.travelmate.entity.Booking> itinerary=reports.getUpcomingItineraryByCustomer(bookings,customer);
                    if(itinerary.isEmpty()) ConsoleFormatter.warning("No upcoming itinerary exists.");
                    else itinerary.forEach(b->{
                        System.out.printf("Booking ID       : %d%n",b.getBookingID());
                        System.out.printf("Booking Type     : %s%n",b.getBookingType());
                        System.out.println("Booking Date     : "+ConsoleFormatter.date(b.getBookingDate()));
                        System.out.println("Status           : "+(b.getStatus()==null?"-":b.getStatus().toUpperCase()));
                        System.out.println("Total Amount     : "+ConsoleFormatter.money(b.getTotalAmount()));
                        ConsoleFormatter.footer();
                    });
                }
            }
            default -> System.out.println("Invalid report.");
        }
    }

    private static void runReport(String sql) throws SQLException {
        try (var ps = DBConnection.getConnection().prepareStatement(sql);
             var rs = ps.executeQuery()) {
            var md = rs.getMetaData();
            int count = md.getColumnCount();
            boolean found = false;
            while (rs.next()) {
                found = true;
                for (int i = 1; i <= count; i++)
                    System.out.print(md.getColumnLabel(i) + "=" + rs.getObject(i) + "  ");
                System.out.println();
            }
            if (!found) System.out.println("No report data available yet.");
        }
    }

    private static void concurrencyDemo() throws InterruptedException, ExecutionException, SQLException {
        System.out.println("\n1. Parallel package pricing");
        System.out.println("2. Bulk booking notifications");
        System.out.println("3. Nightly inventory reconciliation");
        System.out.println("4. Dashboard load");
        int choice=readInt("Choose scenario: ");
        ConcurrencyDemo demo=new ConcurrencyDemo();
        switch(choice){
            case 1 -> demo.runParallelPackagePricing();
            case 2 -> demo.runBulkNotification();
            case 3 -> demo.runInventoryReconciliation();
            case 4 -> demo.runDashboardLoad();
            default -> System.out.println("Invalid scenario.");
        }
    }

    private static void domainOperationsMenu() throws SQLException, InventoryUnavailableException,
            InvalidBookingDateException, BookingCancellationException, RefundCalculationException,
            BookingNotFoundException, PaymentMismatchException {
        JdbcRepository repository=new JdbcRepository();
        ConsoleFormatter.heading("Domain Operations");
        System.out.println("1. Create reserved booking");
        System.out.println("2. Cancel booking");
        System.out.println("3. Record exact payment");
        System.out.println("4. Calculate package price");
        System.out.println("5. View customer itinerary");
        int choice=readInt("Choose domain operation: ");
        switch(choice){
            case 1 -> {
                ConsoleFormatter.heading("Create Reserved Booking");
                int customerId=readInt("Customer ID: ");
                String type=readLine("Booking type (FLIGHT/HOTEL/TOUR): ").toUpperCase();
                int referenceId=readInt("Reference ID: ");
                int quantity=readInt("Quantity: ");
                LocalDate date=parseDate(readLine("Booking date (yyyy-MM-dd): "));
                int id=repository.createBooking(customerId,date,type,referenceId,quantity);
                ConsoleFormatter.success("Booking reserved.");
                System.out.println("Generated Booking ID: "+id);
                System.out.println("Customer ID       : "+customerId);
                System.out.println("Booking Type      : "+type);
                System.out.println("Reference ID      : "+referenceId);
                System.out.println("Booking Date      : "+ConsoleFormatter.date(date));
                System.out.println("Quantity          : "+quantity);
                System.out.println("Booking Status    : PENDING");
                System.out.println("Payment Status    : PENDING");
                ConsoleFormatter.footer();
            }
            case 2 -> { int bookingId=readInt("Booking ID: "); repository.cancelBooking(bookingId);
                ConsoleFormatter.success("Booking "+bookingId+" cancelled and inventory restored.");
                System.out.println("Booking Status: CANCELLED");
                ConsoleFormatter.footer(); }
            case 3 -> { int id=readInt("Booking ID: "); BigDecimal amount=new BigDecimal(readLine("Exact amount (Rs.): "));
                repository.recordPayment(id,amount,LocalDate.now(),readLine("Payment method: "));
                ConsoleFormatter.success("Exact payment recorded.");
                System.out.println("Payment ID     : Created");
                System.out.println("Booking ID     : "+id);
                System.out.println("Amount Paid    : "+ConsoleFormatter.money(amount));
                System.out.println("Payment Status : CONFIRMED");
                ConsoleFormatter.footer(); }
            case 4 -> {
                Flight flight=new FlightService().getFlightById(readInt("Flight ID (0 for none): "));
                Hotel hotel=new HotelService().getHotelById(readInt("Hotel ID (0 for none): "));
                Tour tour=new TourService().getTourById(readInt("Tour ID (0 for none): "));
                com.travelmate.entity.PackageBooking pkg=new com.travelmate.entity.PackageBooking(
                    flight==null||flight.getFlightID()==0?null:flight,
                    hotel==null||hotel.getHotelID()==0?null:hotel,
                    tour==null||tour.getTourID()==0?null:tour);
                ConsoleFormatter.heading("Package Price");
                BigDecimal subtotal=BigDecimal.ZERO;
                if(flight!=null){System.out.println("Flight: "+flight.getFlightNumber()+" - "+ConsoleFormatter.money(flight.getPrice()));subtotal=subtotal.add(flight.getPrice());}
                if(hotel!=null){System.out.println("Hotel : "+hotel.getHotelName()+" - "+ConsoleFormatter.money(hotel.getPricePerNight()));subtotal=subtotal.add(hotel.getPricePerNight());}
                if(tour!=null){System.out.println("Tour  : "+tour.getTourName()+" - "+ConsoleFormatter.money(tour.getPrice()));subtotal=subtotal.add(tour.getPrice());}
                try {
                    BigDecimal total=pkg.calculateTotal();
                    ConsoleFormatter.footer();
                    System.out.println("Subtotal       : "+ConsoleFormatter.money(subtotal));
                    System.out.println("Bundle Discount: "+(subtotal.compareTo(total)==0?"0% (package needs at least 2 components)":"10%"));
                    System.out.println("Final Total    : "+ConsoleFormatter.money(total));
                } catch(IllegalArgumentException e) {
                    ConsoleFormatter.error("A package needs at least two components. No discount was applied.");
                }
            }
            case 5 -> {
                int id=readInt("Customer ID: ");
                com.travelmate.entity.Customer customer=new CustomerService().getCustomerById(id);
                if(customer==null)ConsoleFormatter.warning("Customer with ID "+id+" was not found.");
                else {
                    ConsoleFormatter.heading("Customer Itinerary");
                    System.out.println("Customer: "+customer.getFullName()+" (ID "+customer.getCustomerID()+")");
                    ConsoleFormatter.footer();
                    for(com.travelmate.entity.Booking b:new BookingService().getAllBookings())
                        if(b.getCustomerID()==id) customer.addBooking(b);
                    if(customer.getFullItinerary().isEmpty()) ConsoleFormatter.warning("No bookings are recorded for this customer.");
                    else customer.getFullItinerary().forEach(b->{
                        System.out.printf("Booking ID       : %d%n",b.getBookingID());
                        System.out.println("Booking Type     : "+b.getBookingType());
                        System.out.println("Booking Date     : "+ConsoleFormatter.date(b.getBookingDate()));
                        System.out.println("Status           : "+(b.getStatus()==null?"-":b.getStatus().toUpperCase()));
                        System.out.println("Total Amount     : "+ConsoleFormatter.money(b.getTotalAmount()));
                        ConsoleFormatter.footer();
                    });
                }
            }
            default -> System.out.println("Invalid domain operation.");
        }
    }

    private static void printRows(List<Map<String, Object>> rows) {
        if (rows.isEmpty()) { ConsoleFormatter.warning("No records found."); return; }
        rows.forEach(MainModule::printRow);
    }
    private static void printRow(Map<String, Object> row) {
        if (row == null || row.isEmpty()) ConsoleFormatter.warning("No matching record found.");
        else ConsoleFormatter.printRecord(row);
    }
    private static String entityName(int type) {
        return switch(type) {
            case 1 -> "Customer";
            case 2 -> "Flight";
            case 3 -> "Hotel";
            case 4 -> "Tour";
            case 5 -> "Booking";
            default -> "Payment";
        };
    }
    private static void displaySqlOrInputError(Exception e) {
        if (e instanceof java.sql.SQLException sql) {
            if ("23000".equals(sql.getSQLState()) || sql.getErrorCode()==1062)
                ConsoleFormatter.error("A duplicate record or uniqueness rule prevents this operation.");
            else if (sql.getErrorCode()==1451 || sql.getErrorCode()==1452)
                ConsoleFormatter.error("The operation conflicts with a customer, booking or inventory reference.");
            else if (sql.getErrorCode()==1049 || sql.getErrorCode()==1045)
                ConsoleFormatter.error("Database connection or configuration is invalid.");
            else
                ConsoleFormatter.error("The database could not complete the operation.");
        } else {
            ConsoleFormatter.error("Invalid input: " + e.getMessage());
        }
    }
    private static int readInt(String prompt) {
        while (true) {
            try { return Integer.parseInt(readLine(prompt)); }
            catch (NumberFormatException e) { ConsoleFormatter.error("Enter a valid whole number."); }
        }
    }
    private static LocalDate parseDate(String value) {
        try { return LocalDate.parse(value); }
        catch(Exception e) {
            throw new IllegalArgumentException("Enter a valid date in yyyy-MM-dd format.", e);
        }
    }
    private static String readLine(String prompt) {
        System.out.print(prompt);
        return SC.nextLine().trim();
    }
}
