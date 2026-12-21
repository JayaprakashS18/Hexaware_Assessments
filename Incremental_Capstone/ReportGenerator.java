
package com.travelmate.util;

import com.travelmate.entity.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class ReportGenerator {

    // 1. Most Popular Flight Destinations
    public Map<String, Long> getMostPopularDestinations(
            List<Booking> bookings,
            List<Flight> flights,
            int topN) {

        if (bookings == null || flights == null ||
                bookings.isEmpty() || flights.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<Integer, String> flightDestinations = flights.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(
                        Flight::getFlightID,
                        Flight::getDestination,
                        (a, b) -> a
                ));

        return bookings.stream()
                .filter(Objects::nonNull)
                .filter(b -> "FLIGHT".equalsIgnoreCase(b.getBookingType()))
                .filter(b -> flightDestinations.containsKey(b.getReferenceID()))
                .collect(Collectors.groupingBy(
                        b -> flightDestinations.get(b.getReferenceID()),
                        Collectors.counting()
                ))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(
                        Comparator.reverseOrder()))
                .limit(Math.max(topN, 0))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    // Backward-compatible method
    public Map<String, Long> getMostPopularDestinations(
            List<Booking> bookings, int topN) {

        if (bookings == null || bookings.isEmpty()) {
            return Collections.emptyMap();
        }

        return bookings.stream()
                .filter(Objects::nonNull)
                .filter(b -> "FLIGHT".equalsIgnoreCase(b.getBookingType()))
                .collect(Collectors.groupingBy(
                        b -> "Flight-" + b.getReferenceID(),
                        Collectors.counting()
                ))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(
                        Comparator.reverseOrder()))
                .limit(Math.max(topN, 0))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    // 2. Upcoming Itinerary by Customer
    public List<Booking> getUpcomingItineraryByCustomer(
            List<Booking> bookings, Customer customer) {

        if (bookings == null || customer == null) {
            return Collections.emptyList();
        }

        LocalDate today = LocalDate.now();

        return bookings.stream()
                .filter(Objects::nonNull)
                .filter(b -> b.getCustomerID() == customer.getCustomerID())
                .filter(b -> b.getBookingDate() != null)
                .filter(b -> !b.getBookingDate().isBefore(today))
                .sorted(Comparator.comparing(Booking::getBookingDate))
                .collect(Collectors.toList());
    }

    // 3. Monthly Booking Revenue
    public Map<String, BigDecimal> getMonthlyBookingRevenue(
            List<Booking> bookings) {

        if (bookings == null || bookings.isEmpty()) {
            return Collections.emptyMap();
        }

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM");

        return bookings.stream()
                .filter(Objects::nonNull)
                .filter(b -> b.getBookingDate() != null)
                .collect(Collectors.groupingBy(
                        b -> b.getBookingDate().format(formatter),
                        TreeMap::new,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                b -> b.getTotalAmount() == null
                                        ? BigDecimal.ZERO
                                        : b.getTotalAmount(),
                                BigDecimal::add
                        )
                ));
    }

    // 4. Low Inventory Alerts
    public List<String> getLowInventoryAlerts(
            List<Flight> flights,
            List<Hotel> hotels,
            List<Tour> tours,
            int threshold) {

        List<String> alerts = new ArrayList<>();

        if (threshold < 0) {
            throw new IllegalArgumentException(
                    "Inventory threshold cannot be negative.");
        }

        if (flights != null) {
            flights.stream()
                    .filter(Objects::nonNull)
                    .filter(f -> f.getSeatsAvailable() < threshold)
                    .forEach(f -> alerts.add(
                            "FLIGHT | " + f.getFlightNumber()
                                    + " | Available seats: "
                                    + f.getSeatsAvailable()));
        }

        if (hotels != null) {
            hotels.stream()
                    .filter(Objects::nonNull)
                    .filter(h -> h.getRoomsAvailable() < threshold)
                    .forEach(h -> alerts.add(
                            "HOTEL | " + h.getHotelName()
                                    + " | Available rooms: "
                                    + h.getRoomsAvailable()));
        }

        if (tours != null) {
            tours.stream()
                    .filter(Objects::nonNull)
                    .filter(t -> t.getSlotsAvailable() < threshold)
                    .forEach(t -> alerts.add(
                            "TOUR | " + t.getTourName()
                                    + " | Available slots: "
                                    + t.getSlotsAvailable()));
        }

        return alerts;
    }

    // 5. Cancellation Rate by Booking Type
    public Map<String, Double> getCancellationRateByType(
            List<Booking> bookings) {

        if (bookings == null || bookings.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, List<Booking>> groups = bookings.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(
                        b -> b.getBookingType() == null
                                ? "UNKNOWN"
                                : b.getBookingType().toUpperCase()
                ));

        Map<String, Double> result = new LinkedHashMap<>();

        groups.forEach((type, group) -> {

            long cancelledCount = group.stream()
                    .filter(b -> "CANCELLED".equalsIgnoreCase(
                            b.getStatus() == null ? "" : b.getStatus().trim()))
                    .count();

            double rate = group.isEmpty()
                    ? 0.0
                    : (cancelledCount * 100.0) / group.size();

            result.put(type, rate);
        });

        return result;
    }

    // 6. Top Spending Customers
    public List<Map.Entry<Customer, BigDecimal>> getTopSpendingCustomers(
            List<Booking> bookings, int topN) {

        if (bookings == null || bookings.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Integer, BigDecimal> totals = bookings.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(
                        Booking::getCustomerID,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                b -> b.getTotalAmount() == null
                                        ? BigDecimal.ZERO
                                        : b.getTotalAmount(),
                                BigDecimal::add
                        )
                ));

        return totals.entrySet()
                .stream()
                .sorted(Map.Entry.<Integer, BigDecimal>comparingByValue(
                        Comparator.reverseOrder()))
                .limit(Math.max(topN, 0))
                .map(e -> new AbstractMap.SimpleEntry<>(
                        new Customer(e.getKey(), "", "", "", ""),
                        e.getValue()))
                .collect(Collectors.toList());
    }

    public List<Map.Entry<Customer, BigDecimal>> getTopSpendingCustomers(
            List<Booking> bookings, List<Customer> customers, int topN) {
        if (customers == null || customers.isEmpty()) return Collections.emptyList();
        Map<Integer, Customer> customerMap = customers.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(Customer::getCustomerID, c -> c, (a,b) -> a));
        List<Map.Entry<Customer, BigDecimal>> totals = getTopSpendingCustomers(bookings, topN);
        return totals.stream()
                .filter(e -> customerMap.containsKey(e.getKey().getCustomerID()))
                .map(e -> new AbstractMap.SimpleEntry<>(customerMap.get(e.getKey().getCustomerID()), e.getValue()))
                .collect(Collectors.toList());
    }
}
