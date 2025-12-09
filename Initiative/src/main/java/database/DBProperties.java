package database;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DBProperties {
    private static final Properties properties = new Properties();

    static {
        try {
            properties.load(new FileInputStream("db.properties"));
        } catch (IOException e) {
            Logger.getLogger(DBProperties.class.getName()).log(Level.SEVERE, "Could not load db.properties file", e);
        }
    }

    public static final String DRIVER = properties.getProperty("driver");
    public static final String ADMIN_LOGIN = properties.getProperty("admin_login");
    public static final String ADMIN_PASSWORD = properties.getProperty("admin_password");
    public static final String CONN_URL = properties.getProperty("conn_url");
    public static final String DB_NAME = properties.getProperty("db_name");
}
