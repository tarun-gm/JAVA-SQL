package com.hexaware.orderservice.config;

/**
 * Reads connection settings from environment variables so that credentials
 * never live in source control. toString() deliberately hides everything
 * sensitive so an accidental log line cannot leak the password or URL.
 */
public record DbConfig(String url, String user, String password) {

    public static DbConfig fromEnv() {
        return new DbConfig(
            env("DB_URL", "jdbc:mysql://localhost:3306/order_db?useSSL=false&allowPublicKeyRetrieval=true"),
            env("DB_USER", "orderapp"),
            env("DB_PASSWORD", "orderapp123"));   // local-dev default only
    }

    private static String env(String key, String fallback) {
        String v = System.getenv(key);
        return (v == null || v.isBlank()) ? fallback : v;
    }

    @Override
    public String toString() {
        return "DbConfig[user=" + user + ", url=<hidden>, password=<hidden>]";
    }
}
