package database;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens connections to MySQL.
 * The URL, user and password are read from db.properties (in the project
 * folder) so the password is not written in the source code or on GitHub.
 * Copy db.properties.example to db.properties and fill it in.
 */
public class DatabaseConnection {

    private static final String CONFIG_FILE = "db.properties";

    private static Properties settings;

    private DatabaseConnection() {
        // only static methods
    }

    public static Connection getConnection() throws SQLException {
        Properties p = loadSettings();
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.user"),
                p.getProperty("db.password", ""));
    }

    private static synchronized Properties loadSettings() throws SQLException {
        if (settings != null) {
            return settings;
        }

        Properties p = new Properties();
        Path file = Paths.get(CONFIG_FILE);

        try (InputStream in = Files.exists(file)
                ? new FileInputStream(file.toFile())
                : DatabaseConnection.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {

            if (in == null) {
                throw new SQLException("Database settings not found. Copy db.properties.example "
                        + "to db.properties in the project folder and enter your MySQL details.");
            }
            p.load(in);

        } catch (IOException e) {
            throw new SQLException("Could not read " + CONFIG_FILE + ": " + e.getMessage(), e);
        }

        if (p.getProperty("db.url") == null || p.getProperty("db.user") == null) {
            throw new SQLException(CONFIG_FILE + " must contain db.url and db.user.");
        }

        settings = p;
        return settings;
    }

    // Test the database connection
    public static void main(String[] args) {
        try (Connection connection = getConnection()) {
            System.out.println("Database connected successfully!");
        } catch (SQLException e) {
            System.out.println("Database connection failed!");
            System.out.println(e.getMessage());
        }
    }
}
