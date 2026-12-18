package com.hexaware.orderservice.demo;

import com.hexaware.orderservice.config.ConnectionFactory;
import com.hexaware.orderservice.dao.OrderDao;
import com.hexaware.orderservice.dao.OrderDaoImpl;
import com.hexaware.orderservice.model.Order;
import java.math.BigDecimal;

/** Task 1 - OrderDao: create, findById, updateStatus, list, delete. */
public class CrudDemo {
    public static void run(ConnectionFactory f) {
        DemoSupport.title("TASK 1 - OrderDao CRUD (PreparedStatement + try-with-resources)");
        OrderDao dao = new OrderDaoImpl(f);

        long id = dao.create(Order.newOrder("dave", 2, 3, new BigDecimal("4500.00")));
        System.out.println("create      -> new order id = " + id);
        System.out.println("findById    -> " + dao.findById(id).orElseThrow());
        System.out.println("updateStatus-> " + dao.updateStatus(id, "SHIPPED"));
        System.out.println("findById    -> " + dao.findById(id).orElseThrow().status());
        System.out.println("list        -> " + dao.list().size() + " orders");
        dao.list().forEach(o -> System.out.println("              " + o));
        System.out.println("delete      -> " + dao.delete(id));
        System.out.println("findById    -> " + dao.findById(id).isPresent() + " (empty after delete)");
    }
}
