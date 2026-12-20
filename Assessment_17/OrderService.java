package com.training.order;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;

public class OrderService {

    public long placeOrder(int productId, int quantity) throws SQLException {
        try (Connection con = Db.getConnection()) {
            con.setAutoCommit(false);
            try (CallableStatement cs = con.prepareCall("{CALL sp_place_order(?, ?, ?, ?)}")) {
                cs.setInt(1, productId);
                cs.setInt(2, quantity);
                cs.registerOutParameter(3, Types.BIGINT);
                cs.registerOutParameter(4, Types.VARCHAR);
                cs.execute();

                String status = cs.getString(4);
                long orderId = cs.getLong(3);

                if (!"SUCCESS".equals(status)) {
                    con.rollback();
                    System.out.println("ROLLBACK: " + status + " (no order saved; stock unchanged)");
                    return -1;
                }

                con.commit();
                System.out.println("COMMIT: orderId=" + orderId + ", status=" + status);
                return orderId;
            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }
}
