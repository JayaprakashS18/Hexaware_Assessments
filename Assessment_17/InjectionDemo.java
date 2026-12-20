package com.training.order;

import java.sql.*;

public class InjectionDemo {

    public void run() throws SQLException {
        String payload = "' OR '1'='1' -- ";

        String vulnerableSql = "SELECT product_id, product_name FROM products WHERE product_name = '" + payload + "'";
        try (Connection con = Db.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(vulnerableSql)) {
            int rows = 0;
            while (rs.next()) rows++;
            System.out.println("VULNERABLE Statement: returned " + rows + " product row(s) using injected condition.");
        }

        String safeSql = "SELECT product_id, product_name FROM products WHERE product_name = ?";
        try (Connection con = Db.getConnection(); PreparedStatement ps = con.prepareStatement(safeSql)) {
            ps.setString(1, payload);
            try (ResultSet rs = ps.executeQuery()) {
                int rows = 0;
                while (rs.next()) rows++;
                System.out.println("SAFE PreparedStatement: returned " + rows + " row(s); payload treated as data.");
            }
        }
    }
}
