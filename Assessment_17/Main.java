package com.training.order;

public class Main {
    public static void main(String[] args) {
        try {
            OrderDao dao = new OrderDao();
            OrderService service = new OrderService();

            System.out.println("1) Stored procedure success case");
            service.placeOrder(1, 2);

            System.out.println("\\n2) Stored procedure rollback case (Monitor stock is only 3)");
            service.placeOrder(3, 10);

            System.out.println("\\n3) SQL injection demonstration");
            new InjectionDemo().run();

            System.out.println("\\n4) DAO CRUD demonstration");
            long createdId = dao.create(2, 1, new java.math.BigDecimal("650.00"));
            System.out.println("Created order: " + dao.findById(createdId));
            System.out.println("Updated: " + dao.updateStatus(createdId, "SHIPPED"));
            System.out.println("All orders: " + dao.list());
            System.out.println("View rows: " + dao.listSummary());
            System.out.println("Deleted: " + dao.delete(createdId));

            System.out.println("\\n5) Concurrent order demonstrations");
            new ConcurrentOrderDemo().runPlatformThreads();
            new ConcurrentOrderDemo().runVirtualThreads();

        } catch (Exception ex) {
            System.err.println("Application failed: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
