package com.training.order;

import java.util.concurrent.*;

public class ConcurrentOrderDemo {

    public void runPlatformThreads() throws InterruptedException {
        System.out.println("\\n--- 20 orders using ExecutorService (platform-thread pool) ---");
        ExecutorService executor = Executors.newFixedThreadPool(10);
        runTasks(executor);
    }

    public void runVirtualThreads() throws InterruptedException {
        System.out.println("\\n--- 20 orders using virtual-thread-per-task executor ---");
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        runTasks(executor);
    }

    private void runTasks(ExecutorService executor) throws InterruptedException {
        try (executor) {
            for (int i = 1; i <= 20; i++) {
                final int taskNo = i;
                executor.submit(() -> {
                    try {
                        long id = new OrderService().placeOrder(2, 1);
                        System.out.println("Task " + taskNo + " finished; orderId=" + id);
                    } catch (Exception ex) {
                        System.err.println("Task " + taskNo + " failed: " + ex.getMessage());
                    }
                });
            }
        }
    }
}
