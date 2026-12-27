package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class DatabaseConfig {
    private static final String CONFIG_PATH = "config/db.properties";
    private static final Properties props = new Properties();

    static {
        try (FileInputStream fis = new FileInputStream(CONFIG_PATH)) {
            props.load(fis);
        } catch (IOException e) {
            throw new RuntimeException("Gagal memuat " + CONFIG_PATH + ": " + e.getMessage(), e);
        }
    }

    public static String getHost() {
        return props.getProperty("db.host", "localhost").trim();
    }

    public static String getPort() {
        return props.getProperty("db.port", "3306").trim();
    }

    public static String getName() {
        return props.getProperty("db.name").trim();
    }

    public static String getUser() {
        return props.getProperty("db.user", props.getProperty("db.username")).trim();
    }

    public static String getPassword() {
        return props.getProperty("db.password", "").trim();
    }

    public static String getJdbcUrl() {
        String url = props.getProperty("db.url", "").trim();
        if (!url.isEmpty()) {
            return url;
        }
        return "jdbc:mysql://" + getHost() + ":" + getPort() + "/" + getName()
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    }
}