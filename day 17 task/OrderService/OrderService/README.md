# OrderService – Day 17, Set 1 (Order Service Persistence Layer)

Java 21 · JDBC · MySQL 8 · Maven

## Project structure
```
OrderService/
├── pom.xml
├── README.md
├── sql/
│   ├── 01_schema.sql            products, orders, order_audit
│   ├── 02_seed.sql              sample data
│   ├── 03_sp_place_order.sql    stored procedure (IN + OUT params)
│   ├── 04_vw_order_summary.sql  view
│   ├── 05_app_user.sql          least-privilege DB user
│   └── run_all.sh
├── docs/
│   └── console-output.txt       real run: CRUD, rollback, injection, view, concurrency
└── src/main/java/com/hexaware/orderservice/
    ├── Main.java                runs all tasks
    ├── config/    DbConfig, ConnectionFactory
    ├── dao/       OrderDao, OrderDaoImpl, OrderSummaryDao
    ├── service/   OrderPlacementService   (CallableStatement + transaction)
    ├── model/     Order, OrderSummary, PlacedOrder  (records)
    ├── exception/ DataAccessException, InsufficientStockException, ProductNotFoundException
    └── demo/      CrudDemo, RollbackDemo, SqlInjectionDemo, ViewDemo, ConcurrentOrderDemo
```

## How to run
```bash
./sql/run_all.sh root                 # creates order_db, procedure, view, app user
export DB_PASSWORD=orderapp123        # optional: DB_URL, DB_USER, DB_PASSWORD
mvn compile exec:java
```
Without Maven: put `mysql-connector-j-8.4.0.jar` on the classpath and run
`javac -d out $(find src -name '*.java') && java -cp out:mysql-connector-j-8.4.0.jar com.hexaware.orderservice.Main`

> Note: the sample output in `docs/console-output.txt` was produced against a real MySQL 8.0 server
> using the MariaDB JDBC driver (the sandbox could not download Connector/J). The code uses only
> standard JDBC, so it behaves the same with `mysql-connector-j`.

## Task → file map
| Task | Where |
|---|---|
| 1. OrderDao CRUD | `dao/OrderDaoImpl`, `demo/CrudDemo` |
| 2. CallableStatement + rollback | `service/OrderPlacementService`, `sql/03_sp_place_order.sql`, `demo/RollbackDemo` |
| 3. SQL injection | `demo/SqlInjectionDemo` |
| 4. View → records | `dao/OrderSummaryDao`, `demo/ViewDemo` |
| 5. Concurrent orders | `demo/ConcurrentOrderDemo` |

## Key points (for viva)
* **Rollback:** the procedure inserts the order + audit rows *before* taking stock. If stock is short it
  `SIGNAL`s SQLSTATE 45000; JDBC calls `rollback()`, so both rows vanish (orders and audit counts unchanged
  in the console evidence). The procedure never commits – the caller owns the transaction.
* **Injection:** `... WHERE customer_name = '` + input + `'` with input `nobody' OR '1'='1` returns every row.
  A `PreparedStatement` sends the value as data, so it matches nothing.
* **Why a connection per task:** a `Connection` is not thread-safe and holds one session/transaction;
  commit/rollback affect everything on it. Sharing it would mix tasks' transactions and SQL streams.
  `SELECT … FOR UPDATE` in the procedure serialises orders for the same product, so stock never goes negative
  (15 stock + 20 orders ⇒ exactly 15 placed, 5 rejected).
* **Security:** credentials come from environment variables; `DbConfig.toString()` and connection errors
  never print the password or URL.
