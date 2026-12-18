package com.hexaware.statement;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.Executors;

/**
 * Minimal customer-statement service used to demonstrate containerisation.
 *   GET /health -> liveness  (process is up; does not touch the database)
 *   GET /ready  -> readiness (can reach MySQL with the injected credentials)
 * Credentials come from SecretResolver (env var or mounted file); they are never printed.
 */
public class StatementServiceApplication {

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(SecretResolver.get("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/health", ex -> respond(ex, 200, "{\"status\":\"UP\"}"));
        server.createContext("/ready", StatementServiceApplication::ready);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.start();
        System.out.println("statement-service listening on :" + port);
    }

    private static void ready(HttpExchange ex) throws IOException {
        try {
            checkDatabase();
            respond(ex, 200, "{\"status\":\"READY\",\"database\":\"UP\"}");
        } catch (SQLException | IllegalStateException e) {
            // Log only the SQLState / exception type - never the URL or password.
            String detail = (e instanceof SQLException s) ? "SQLState=" + s.getSQLState() : e.getClass().getSimpleName();
            System.err.println("readiness check failed: " + detail);
            respond(ex, 503, "{\"status\":\"NOT_READY\",\"database\":\"DOWN\"}");
        }
    }

    private static void checkDatabase() throws SQLException {
        String url = SecretResolver.get("DB_URL", null);
        if (url == null) throw new IllegalStateException("DB_URL not configured");
        Properties p = new Properties();
        p.setProperty("user", SecretResolver.get("DB_USER", ""));
        p.setProperty("password", SecretResolver.get("DB_PASSWORD", ""));
        DriverManager.setLoginTimeout(3);
        try (Connection c = DriverManager.getConnection(url, p);
             var st = c.createStatement();
             var rs = st.executeQuery("SELECT VERSION()")) {
            rs.next();
        }
    }

    private static void respond(HttpExchange ex, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json");
        ex.sendResponseHeaders(status, bytes.length);
        try (var os = ex.getResponseBody()) { os.write(bytes); }
    }
}
