package com.travelmate.dao;

import com.travelmate.util.DBConnection;
import com.travelmate.exception.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Reusable JDBC data-access component. Table and column names are selected only
 * from this allow-list; all user-supplied values use PreparedStatement parameters.
 */
public class JdbcRepository {
    private static final Map<String, List<String>> COLUMNS = Map.of(
        "Customer", List.of("FirstName", "LastName", "Email", "PassportNumber"),
        "Flight", List.of("FlightNumber", "Origin", "Destination", "DepartureTime", "SeatsAvailable", "Price"),
        "Hotel", List.of("HotelName", "City", "RoomsAvailable", "PricePerNight"),
        "Tour", List.of("TourName", "City", "SlotsAvailable", "Price"),
        "Booking", List.of("CustomerID", "BookingDate", "BookingType", "ReferenceID", "Status", "TotalAmount"),
        "Payment", List.of("BookingID", "AmountPaid", "PaymentDate", "Method")
    );

    private String checkedTable(String table) {
        if (!COLUMNS.containsKey(table)) throw new IllegalArgumentException("Unsupported table: " + table);
        return table;
    }

    public List<String> getColumns(String table) { return COLUMNS.get(checkedTable(table)); }

    public List<Map<String, Object>> findAll(String table) throws SQLException {
        table = checkedTable(table);
        String sql = "SELECT * FROM " + table + " ORDER BY 1";
        List<Map<String, Object>> rows = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData md = rs.getMetaData();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= md.getColumnCount(); i++)
                    row.put(md.getColumnLabel(i), rs.getObject(i));
                rows.add(row);
            }
        }
        return rows;
    }

    public Map<String, Object> findById(String table, int id) throws SQLException {
        table = checkedTable(table);
        String sql = "SELECT * FROM " + table + " WHERE " + idColumn(table) + " = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Collections.emptyMap();
                ResultSetMetaData md = rs.getMetaData();
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= md.getColumnCount(); i++)
                    row.put(md.getColumnLabel(i), rs.getObject(i));
                return row;
            }
        }
    }

    public int insert(String table, Map<String, Object> values) throws SQLException {
        table = checkedTable(table);
        List<String> columns = validatedColumns(table, values);
        String names = String.join(", ", columns);
        String marks = String.join(", ", Collections.nCopies(columns.size(), "?"));
        String sql = "INSERT INTO " + table + " (" + names + ") VALUES (" + marks + ")";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, columns, values);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public boolean update(String table, int id, Map<String, Object> values) throws SQLException {
        table = checkedTable(table);
        List<String> columns = validatedColumns(table, values);
        if (columns.isEmpty()) return false;
        StringJoiner assignments = new StringJoiner(", ");
        for (String c : columns) assignments.add(c + " = ?");
        String sql = "UPDATE " + table + " SET " + assignments + " WHERE " + idColumn(table) + " = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            bind(ps, columns, values);
            ps.setInt(columns.size() + 1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String table, int id) throws SQLException {
        table = checkedTable(table);
        String sql = "DELETE FROM " + table + " WHERE " + idColumn(table) + " = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Atomically reserves inventory and creates a single-component booking. */
    public int createBooking(int customerId, LocalDate bookingDate, String bookingType,
                                 int referenceId, int quantity) throws SQLException,
                                 InventoryUnavailableException, InvalidBookingDateException,
                                 BookingNotFoundException {
            if (bookingDate == null || bookingDate.isBefore(LocalDate.now()))
                throw new InvalidBookingDateException("Booking date cannot be in the past.");
            if (quantity <= 0) throw new InventoryUnavailableException("Reservation quantity must be positive.");
            Connection c = DBConnection.getConnection();
            boolean old = c.getAutoCommit();
            try {
                c.setAutoCommit(false);
                c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
                try (PreparedStatement customer = c.prepareStatement("SELECT CustomerID FROM Customer WHERE CustomerID=?")) {
                    customer.setInt(1, customerId);
                    try (ResultSet rs = customer.executeQuery()) { if (!rs.next()) throw new BookingNotFoundException("Customer not found."); }
                }
                String inventorySql;
                String inventoryIdColumn;
                String inventoryColumn;
                switch (bookingType.toUpperCase()) {
                    case "FLIGHT" -> { inventorySql="SELECT SeatsAvailable, Price FROM Flight WHERE FlightID=? FOR UPDATE"; inventoryIdColumn="Flight"; inventoryColumn="SeatsAvailable"; }
                    case "HOTEL" -> { inventorySql="SELECT RoomsAvailable, PricePerNight FROM Hotel WHERE HotelID=? FOR UPDATE"; inventoryIdColumn="Hotel"; inventoryColumn="RoomsAvailable"; }
                    case "TOUR" -> { inventorySql="SELECT SlotsAvailable, Price FROM Tour WHERE TourID=? FOR UPDATE"; inventoryIdColumn="Tour"; inventoryColumn="SlotsAvailable"; }
                    default -> throw new IllegalArgumentException("Unsupported booking type.");
                }
                int available;
                BigDecimal price;
                try (PreparedStatement ps=c.prepareStatement(inventorySql)) {
                    ps.setInt(1, referenceId);
                    try(ResultSet rs=ps.executeQuery()) {
                        if(!rs.next()) throw new BookingNotFoundException(inventoryIdColumn+" not found.");
                        available=rs.getInt(inventoryColumn); price=rs.getBigDecimal(inventoryColumn.equals("SeatsAvailable")?"Price":inventoryColumn.equals("RoomsAvailable")?"PricePerNight":"Price");
                    }
                }
                if (available < quantity) throw new InventoryUnavailableException("Insufficient inventory for "+bookingType+".");
                String updateSql = switch (bookingType.toUpperCase()) {
                    case "FLIGHT" -> "UPDATE Flight SET SeatsAvailable=SeatsAvailable-? WHERE FlightID=?";
                    case "HOTEL" -> "UPDATE Hotel SET RoomsAvailable=RoomsAvailable-? WHERE HotelID=?";
                    default -> "UPDATE Tour SET SlotsAvailable=SlotsAvailable-? WHERE TourID=?";
                };
                try(PreparedStatement ps=c.prepareStatement(updateSql)) { ps.setInt(1,quantity); ps.setInt(2,referenceId); ps.executeUpdate(); }
                BigDecimal total=price.multiply(BigDecimal.valueOf(quantity));
                try(PreparedStatement ps=c.prepareStatement(
                    "INSERT INTO Booking(CustomerID,BookingDate,BookingType,ReferenceID,Status,TotalAmount) VALUES(?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1,customerId); ps.setDate(2,java.sql.Date.valueOf(bookingDate)); ps.setString(3,bookingType.toUpperCase());
                    ps.setInt(4,referenceId); ps.setString(5,"Pending"); ps.setBigDecimal(6,total); ps.executeUpdate();
                    try(ResultSet keys=ps.getGeneratedKeys()){ if(keys.next()){ c.commit(); return keys.getInt(1); } }
                }
                throw new SQLException("Booking insert did not return an ID.");
            } catch (SQLException | InventoryUnavailableException | BookingNotFoundException e) {
                try { c.rollback(); } catch(SQLException ignored) {}
                if (e instanceof SQLException) throw (SQLException)e;
                if (e instanceof InventoryUnavailableException) throw (InventoryUnavailableException)e;
                throw (BookingNotFoundException)e;
            } finally {
                c.setAutoCommit(old);
            }
        }

        /** Cancels once and restores inventory in the same transaction. */
        public void cancelBooking(int bookingId) throws SQLException, BookingCancellationException,
                                                      BookingNotFoundException, RefundCalculationException {
            Connection c=DBConnection.getConnection();
            boolean old=c.getAutoCommit();
            try {
                c.setAutoCommit(false);
                try(PreparedStatement ps=c.prepareStatement("SELECT CustomerID,BookingType,ReferenceID,Status,TotalAmount FROM Booking WHERE BookingID=? FOR UPDATE")) {
                    ps.setInt(1,bookingId);
                    try(ResultSet rs=ps.executeQuery()) {
                        if(!rs.next()) throw new BookingNotFoundException("Booking not found.");
                        String status=rs.getString("Status");
                        if("Cancelled".equalsIgnoreCase(status)) throw new BookingCancellationException("Booking is already cancelled.");
                        if("Completed".equalsIgnoreCase(status)) throw new BookingCancellationException("A completed booking cannot be cancelled.");
                        String type=rs.getString("BookingType");
                        int ref=rs.getInt("ReferenceID");
                        BigDecimal total=rs.getBigDecimal("TotalAmount");
                        if(total==null||total.compareTo(BigDecimal.ZERO)<0) throw new RefundCalculationException("Invalid refund amount.");
                        String restore=switch(type.toUpperCase()) {
                            case "FLIGHT"->"UPDATE Flight SET SeatsAvailable=SeatsAvailable+1 WHERE FlightID=?";
                            case "HOTEL"->"UPDATE Hotel SET RoomsAvailable=RoomsAvailable+1 WHERE HotelID=?";
                            case "TOUR"->"UPDATE Tour SET SlotsAvailable=SlotsAvailable+1 WHERE TourID=?";
                            default->throw new BookingCancellationException("Unsupported booking type.");
                        };
                        try(PreparedStatement upd=c.prepareStatement(restore)){upd.setInt(1,ref);upd.executeUpdate();}
                    }
                }
                try(PreparedStatement ps=c.prepareStatement("UPDATE Booking SET Status='Cancelled' WHERE BookingID=?")){
                    ps.setInt(1,bookingId); ps.executeUpdate();
                }
                c.commit();
            } catch(SQLException|BookingCancellationException|BookingNotFoundException|RefundCalculationException e){
                try{c.rollback();}catch(SQLException ignored){}
                if(e instanceof SQLException)throw (SQLException)e;
                if(e instanceof BookingCancellationException)throw (BookingCancellationException)e;
                if(e instanceof BookingNotFoundException)throw (BookingNotFoundException)e;
                throw (RefundCalculationException)e;
            } finally { c.setAutoCommit(old); }
        }

        public void recordPayment(int bookingId, BigDecimal amount, LocalDate date, String method)
                throws SQLException, PaymentMismatchException, BookingNotFoundException {
            if(amount==null||amount.compareTo(BigDecimal.ZERO)<=0) throw new PaymentMismatchException("Payment amount must be positive.");
            Connection c=DBConnection.getConnection(); boolean old=c.getAutoCommit();
            try {
                c.setAutoCommit(false);
                BigDecimal total;
                try(PreparedStatement ps=c.prepareStatement("SELECT TotalAmount FROM Booking WHERE BookingID=? FOR UPDATE")){
                    ps.setInt(1,bookingId);
                    try(ResultSet rs=ps.executeQuery()){if(!rs.next())throw new BookingNotFoundException("Booking not found.");total=rs.getBigDecimal(1);}
                }
                if(amount.compareTo(total)!=0) throw new PaymentMismatchException("Payment amount does not match booking total.");
                try(PreparedStatement ps=c.prepareStatement("INSERT INTO Payment(BookingID,AmountPaid,PaymentDate,Method) VALUES(?,?,?,?)")){
                    ps.setInt(1,bookingId);ps.setBigDecimal(2,amount);ps.setDate(3,java.sql.Date.valueOf(date==null?LocalDate.now():date));ps.setString(4,method);ps.executeUpdate();
                }
                try(PreparedStatement ps=c.prepareStatement("UPDATE Booking SET Status='Confirmed' WHERE BookingID=?")){
                    ps.setInt(1,bookingId);ps.executeUpdate();
                }
                c.commit();
            } catch(SQLException|PaymentMismatchException|BookingNotFoundException e){
                try{c.rollback();}catch(SQLException ignored){}
                if(e instanceof SQLException)throw (SQLException)e;
                if(e instanceof PaymentMismatchException)throw (PaymentMismatchException)e;
                throw (BookingNotFoundException)e;
            } finally {c.setAutoCommit(old);}
        }

    private List<String> validatedColumns(String table, Map<String, Object> values) {
        List<String> allowed = COLUMNS.get(table);
        List<String> result = new ArrayList<>();
        for (String key : values.keySet()) {
            if (!allowed.contains(key)) throw new IllegalArgumentException("Invalid column " + key + " for " + table);
            result.add(key);
        }
        if (result.isEmpty()) throw new IllegalArgumentException("At least one field is required.");
        return result;
    }

    private void bind(PreparedStatement ps, List<String> columns, Map<String, Object> values) throws SQLException {
        for (int i = 0; i < columns.size(); i++) ps.setObject(i + 1, values.get(columns.get(i)));
    }

    private String idColumn(String table) {
        return switch (table) {
            case "Customer" -> "CustomerID";
            case "Flight" -> "FlightID";
            case "Hotel" -> "HotelID";
            case "Tour" -> "TourID";
            case "Booking" -> "BookingID";
            case "Payment" -> "PaymentID";
            default -> throw new IllegalArgumentException("Unsupported table");
        };
    }
}
