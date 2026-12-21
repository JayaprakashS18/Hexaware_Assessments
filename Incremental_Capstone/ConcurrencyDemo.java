package com.travelmate.util;

import com.travelmate.dao.*;
import com.travelmate.entity.*;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ConcurrencyDemo {
    public void runParallelPackagePricing() throws InterruptedException, ExecutionException {
        LocalDateTime start=LocalDateTime.now();
        ConsoleFormatter.heading("Parallel Package Pricing");
        System.out.println("Start: "+start.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        ExecutorService pool=Executors.newFixedThreadPool(3);
        try {
            FlightService fs=new FlightService(); HotelService hs=new HotelService(); TourService ts=new TourService();
            Future<List<Flight>> flights=pool.submit(fs::getAllFlights);
            Future<List<Hotel>> hotels=pool.submit(hs::getAllHotels);
            Future<List<Tour>> tours=pool.submit(ts::getAllTours);
            PackageBooking pkg=new PackageBooking(
                flights.get().stream().findFirst().orElse(null),
                hotels.get().stream().findFirst().orElse(null),
                tours.get().stream().findFirst().orElse(null));
            ConsoleFormatter.success("Inventory checks completed.");
            ConsoleFormatter.success("Calculated package price: "+ConsoleFormatter.money(pkg.calculateTotal()));
        } finally {pool.shutdown();}
        LocalDateTime end=LocalDateTime.now();
        System.out.println("End: "+end.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        System.out.println("Duration: "+Duration.between(start,end).toMillis()+" ms");
    }

    public void runBulkNotification() throws InterruptedException, ExecutionException, SQLException {
        LocalDateTime start=LocalDateTime.now();
        ConsoleFormatter.heading("Bulk Booking Notifications");
        System.out.println("Start: "+start.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        ExecutorService pool=Executors.newFixedThreadPool(4);
        try {
            List<Booking> bookings=new BookingService().getAllBookings();
            List<Callable<String>> jobs=new ArrayList<>();
            bookings.stream().filter(b->"Confirmed".equalsIgnoreCase(b.getStatus()))
                .forEach(b->jobs.add(()->"[MOCK EMAIL] Booking "+b.getBookingID()+" confirmed"));
            if(jobs.isEmpty())ConsoleFormatter.warning("No confirmed bookings were available.");
            for(Future<String> f:pool.invokeAll(jobs))System.out.println(f.get());
        } finally {pool.shutdown();}
        LocalDateTime end=LocalDateTime.now();
        System.out.println("End: "+end.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        System.out.println("Duration: "+Duration.between(start,end).toMillis()+" ms");
    }

    public void runInventoryReconciliation() throws SQLException {
        LocalDateTime start=LocalDateTime.now();
        ConsoleFormatter.heading("Nightly Inventory Reconciliation");
        System.out.println("Start: "+start.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        ConsoleFormatter.warning("No timed hold-expiry configuration is present. Existing Pending bookings remain held.");
        LocalDateTime end=LocalDateTime.now();
        System.out.println("End: "+end.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        System.out.println("Duration: "+Duration.between(start,end).toMillis()+" ms");
    }

    public void runDashboardLoad() throws InterruptedException, ExecutionException {
        LocalDateTime start=LocalDateTime.now();
        ConsoleFormatter.heading("Dashboard Load");
        System.out.println("Start: "+start.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        ExecutorService pool=Executors.newFixedThreadPool(3);
        try {
            Future<List<Booking>> bookings=pool.submit(()->new BookingService().getAllBookings());
            Future<List<String>> alerts=pool.submit(()->new ReportGenerator().getLowInventoryAlerts(
                new FlightService().getAllFlights(),new HotelService().getAllHotels(),new TourService().getAllTours(),5));
            Future<List<Payment>> payments=pool.submit(()->new PaymentService().getAllPayments());
            ConsoleFormatter.success("Today's bookings: "+bookings.get().stream().filter(b->java.time.LocalDate.now().equals(b.getBookingDate())).count());
            ConsoleFormatter.success("Low inventory items: "+alerts.get().size());
            ConsoleFormatter.success("Payment records loaded: "+payments.get().size());
        } finally {pool.shutdown();}
        LocalDateTime end=LocalDateTime.now();
        System.out.println("End: "+end.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        System.out.println("Duration: "+Duration.between(start,end).toMillis()+" ms");
    }
}
