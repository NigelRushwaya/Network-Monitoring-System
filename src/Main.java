import javax.swing.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class Main {

    public static void main(String[] args) {

        // Create database tables
        createDatabase();

        // Start login window
        SwingUtilities.invokeLater(() -> {
            new Login().setVisible(true);
        });
    }

    public static void createDatabase() {

        try {

            Connection conn =
                    DriverManager.getConnection("jdbc:sqlite:users.db");

            Statement stmt = conn.createStatement();

            // Users table
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS users (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "username TEXT," +
                            "password TEXT," +
                            "role TEXT)"
            );

            // Default admin user
            stmt.execute(
                    "INSERT OR IGNORE INTO users (id, username, password, role) " +
                            "VALUES (1, 'admin', 'admin123', 'admin')"
            );

            // Monitoring history table
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS monitoring (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "server TEXT," +
                            "response INTEGER," +
                            "cpu REAL," +
                            "memory REAL," +
                            "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP)"
            );

            stmt.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}