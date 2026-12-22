package com.hexaware.genai.util;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DbConnection {
    private static Connection connection;
    private DbConnection() { }
    public static synchronized Connection getConnection() throws SQLException {
        try (InputStream input = DbConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) throw new SQLException("db.properties was not found in src/main/resources.");
            Properties properties = new Properties(); properties.load(input);
            String url = "jdbc:mysql://" + properties.getProperty("db.host") + ":" + properties.getProperty("db.port") + "/" + properties.getProperty("db.name") + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
            if (connection == null || connection.isClosed()) connection = DriverManager.getConnection(url, properties.getProperty("db.username"), properties.getProperty("db.password"));
            return connection;
        } catch (IOException ex) { throw new SQLException("Unable to read database settings.", ex); }
    }
    public static synchronized void closeConnection() throws SQLException { if (connection != null && !connection.isClosed()) connection.close(); }
}
