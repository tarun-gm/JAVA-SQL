package com.hexaware.orderservice;

import com.hexaware.orderservice.config.ConnectionFactory;
import com.hexaware.orderservice.config.DbConfig;
import com.hexaware.orderservice.demo.*;

/** Runs every task of Set 1 in order and prints the console evidence. */
public class Main {
    public static void main(String[] args) throws Exception {
        DbConfig config = DbConfig.fromEnv();
        System.out.println("Connecting with " + config);          // password/URL are hidden
        ConnectionFactory factory = new ConnectionFactory(config);

        CrudDemo.run(factory);
        RollbackDemo.run(factory);
        SqlInjectionDemo.run(factory);
        ViewDemo.run(factory);
        ConcurrentOrderDemo.run(factory);
    }
}
