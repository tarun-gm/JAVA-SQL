package com.hexaware.orderservice.demo;

import com.hexaware.orderservice.config.ConnectionFactory;
import com.hexaware.orderservice.dao.OrderSummaryDao;
import com.hexaware.orderservice.model.OrderSummary;
import java.util.List;

/** Task 4 - read vw_order_summary and map to records. */
public class ViewDemo {
    public static void run(ConnectionFactory f) {
        DemoSupport.title("TASK 4 - vw_order_summary mapped to OrderSummary records");
        List<OrderSummary> rows = new OrderSummaryDao(f).findAll();
        System.out.printf("%-4s %-8s %-12s %-4s %-10s %-8s%n",
            "ID", "CUSTOMER", "PRODUCT", "QTY", "TOTAL", "STATUS");
        rows.forEach(r -> System.out.printf("%-4d %-8s %-12s %-4d %-10s %-8s%n",
            r.orderId(), r.customerName(), r.productName(), r.quantity(), r.totalAmount(), r.status()));
        System.out.println("(" + rows.size() + " rows)");
    }
}
