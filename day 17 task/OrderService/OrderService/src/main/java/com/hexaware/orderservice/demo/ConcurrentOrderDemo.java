package com.hexaware.orderservice.demo;

import com.hexaware.orderservice.config.ConnectionFactory;
import com.hexaware.orderservice.exception.InsufficientStockException;
import com.hexaware.orderservice.service.OrderPlacementService;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Task 5 - 20 concurrent orders with a fixed pool and a virtual-thread-per-task executor. */
public class ConcurrentOrderDemo {

    private static final int KEYBOARD = 2;
    private static final int ORDERS = 20;

    public static void run(ConnectionFactory f) throws Exception {
        DemoSupport.title("TASK 5 - 20 concurrent orders (ExecutorService)");

        // Run 1: platform threads, enough stock for every order
        DemoSupport.setStock(f, KEYBOARD, 20);
        try (ExecutorService pool = Executors.newFixedThreadPool(5)) {
            execute("Fixed thread pool (5 platform threads), stock=20", pool, f);
        }

        // Run 2: virtual threads, stock deliberately too small -> 5 must be rejected
        DemoSupport.setStock(f, KEYBOARD, 15);
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            execute("Virtual-thread-per-task executor, stock=15", pool, f);
        }

        System.out.println();
        System.out.println("Why each task needs its OWN Connection:");
        System.out.println("  * A JDBC Connection is NOT thread-safe: it carries one session, one transaction and one");
        System.out.println("    statement stream. Two threads sharing it would interleave their SQL on one socket.");
        System.out.println("  * setAutoCommit(false)/commit()/rollback() apply to the whole connection, so one task's");
        System.out.println("    commit would also commit (or its rollback would undo) another task's work.");
        System.out.println("  * Separate connections let MySQL isolate the transactions and use row locks");
        System.out.println("    (SELECT ... FOR UPDATE in the procedure) to serialise access to the same product.");
    }

    private static void execute(String label, ExecutorService pool, ConnectionFactory f) throws Exception {
        OrderPlacementService svc = new OrderPlacementService(f);
        AtomicInteger ok = new AtomicInteger(), rejected = new AtomicInteger();
        List<Callable<String>> tasks = new ArrayList<>();
        for (int i = 1; i <= ORDERS; i++) {
            final int n = i;
            tasks.add(() -> {
                try {
                    var placed = svc.placeOrder("customer-" + n, KEYBOARD, 1);
                    ok.incrementAndGet();
                    return "task " + n + " [" + Thread.currentThread().isVirtual() + "] OK orderId=" + placed.orderId();
                } catch (InsufficientStockException e) {
                    rejected.incrementAndGet();
                    return "task " + n + " REJECTED (insufficient stock)";
                }
            });
        }
        long t0 = System.nanoTime();
        List<Future<String>> results = pool.invokeAll(tasks);
        long ms = (System.nanoTime() - t0) / 1_000_000;

        System.out.println();
        System.out.println("-- " + label);
        int shown = 0;
        for (Future<String> r : results) { if (shown++ < 4 || r.get().contains("REJECTED")) System.out.println("   " + r.get()); }
        System.out.printf("   ... placed=%d rejected=%d finalStock=%d time=%d ms%n",
            ok.get(), rejected.get(), DemoSupport.stock(f, KEYBOARD), ms);
    }
}
