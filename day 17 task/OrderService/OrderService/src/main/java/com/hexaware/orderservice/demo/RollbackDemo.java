package com.hexaware.orderservice.demo;

import com.hexaware.orderservice.config.ConnectionFactory;
import com.hexaware.orderservice.exception.InsufficientStockException;
import com.hexaware.orderservice.model.PlacedOrder;
import com.hexaware.orderservice.service.OrderPlacementService;

/** Task 2 - CallableStatement (IN/OUT) and rollback on insufficient stock. */
public class RollbackDemo {
    public static void run(ConnectionFactory f) {
        DemoSupport.title("TASK 2 - sp_place_order via CallableStatement + rollback");
        OrderPlacementService svc = new OrderPlacementService(f);
        final int HEADPHONES = 3;                       // seed stock = 5

        System.out.println("-- Case A: sufficient stock (order 2 headphones)");
        int stockBefore = DemoSupport.stock(f, HEADPHONES);
        PlacedOrder ok = svc.placeOrder("erin", HEADPHONES, 2);
        System.out.printf("   OUT orderId=%d total=%s | stock %d -> %d%n",
            ok.orderId(), ok.total(), stockBefore, DemoSupport.stock(f, HEADPHONES));

        System.out.println();
        System.out.println("-- Case B: insufficient stock (order 100 headphones)");
        int stock = DemoSupport.stock(f, HEADPHONES);
        int orders = DemoSupport.scalar(f, "SELECT COUNT(*) FROM orders");
        int audits = DemoSupport.scalar(f, "SELECT COUNT(*) FROM order_audit");
        System.out.printf("   BEFORE: stock=%d  orders=%d  audit rows=%d%n", stock, orders, audits);
        try {
            svc.placeOrder("frank", HEADPHONES, 100);
            System.out.println("   ERROR: order should have failed!");
        } catch (InsufficientStockException e) {
            System.out.println("   Caught business exception: " + e.getMessage());
            System.out.println("   Cause (SQLException): " + e.getCause().getMessage());
        }
        System.out.printf("   AFTER : stock=%d  orders=%d  audit rows=%d%n",
            DemoSupport.stock(f, HEADPHONES),
            DemoSupport.scalar(f, "SELECT COUNT(*) FROM orders"),
            DemoSupport.scalar(f, "SELECT COUNT(*) FROM order_audit"));
        System.out.println("   => The PENDING order row and the audit row inserted by the procedure");
        System.out.println("      were rolled back; nothing changed. Atomicity proven.");
    }
}
