
package com.fleetflow.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class PropertyUtil {
    private static final Properties properties = new Properties();

    static {
        try (FileInputStream file = new FileInputStream("db.properties")) {
            properties.load(file);
        } catch (IOException e) {
            throw new RuntimeException("Unable to load db.properties", e);
        }
    }

    public static String getPropertyString() {
        return "jdbc:mysql://" +
                properties.getProperty("hostname") + ":" +
                properties.getProperty("port") + "/" +
                properties.getProperty("database") +
                "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    }

    public static String getProperty(String key) {
        return properties.getProperty(key);
    }
}
