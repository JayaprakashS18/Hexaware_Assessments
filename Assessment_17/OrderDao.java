package com.training.order;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDao {

    public long create(int productId, int quantity, java.math.BigDecimal unitPrice) throws SQLException {
        String sql = "INSERT INTO orders(product_id, quantity, unit_price, total_amount, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, productId);
            ps.setInt(2, quantity);
            ps.setBigDecimal(3, unitPrice);
            ps.setBigDecimal(4, unitPrice.multiply(java.math.BigDecimal.valueOf(quantity)));
            ps.setString(5, "PLACED");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                throw new SQLException("Order insert did not return an ID");
            }
        }
    }

    public Order findById(long orderId) throws SQLException {
        String sql = "SELECT order_id, product_id, quantity, unit_price, total_amount, status, created_at FROM orders WHERE order_id = ?";
        try (Connection con = Db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapOrder(rs) : null;
            }
        }
    }

    public boolean updateStatus(long orderId, String status) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";
        try (Connection con = Db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, orderId);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(long orderId) throws SQLException {
        String sql = "DELETE FROM orders WHERE order_id = ?";
        try (Connection con = Db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            return ps.executeUpdate() == 1;
        }
    }

    public List<Order> list() throws SQLException {
        String sql = "SELECT order_id, product_id, quantity, unit_price, total_amount, status, created_at FROM orders ORDER BY order_id";
        List<Order> result = new ArrayList<>();
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) result.add(mapOrder(rs));
        }
        return result;
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Timestamp timestamp = rs.getTimestamp("created_at");
        return new Order(rs.getLong("order_id"), rs.getInt("product_id"), rs.getInt("quantity"),
                rs.getBigDecimal("unit_price"), rs.getBigDecimal("total_amount"),
                rs.getString("status"), timestamp == null ? null : timestamp.toLocalDateTime());
    }

    public List<OrderSummary> listSummary() throws SQLException {
        String sql = "SELECT order_id, product_name, quantity, unit_price, total_amount, status, created_at FROM vw_order_summary ORDER BY order_id";
        List<OrderSummary> result = new ArrayList<>();
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp timestamp = rs.getTimestamp("created_at");
                result.add(new OrderSummary(rs.getLong("order_id"), rs.getString("product_name"),
                        rs.getInt("quantity"), rs.getBigDecimal("unit_price"),
                        rs.getBigDecimal("total_amount"), rs.getString("status"),
                        timestamp == null ? null : timestamp.toLocalDateTime()));
            }
        }
        return result;
    }
}
