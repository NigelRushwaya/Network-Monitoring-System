import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class Database {

    public static void initDatabase() {

        try {

            Connection conn = DriverManager.getConnection("jdbc:sqlite:users.db");

            Statement stmt = conn.createStatement();

            String sql = "CREATE TABLE IF NOT EXISTS users (" +
                    "username TEXT PRIMARY KEY," +
                    "password TEXT," +
                    "role TEXT)";

            stmt.execute(sql);

            // Default Admin
            stmt.execute("INSERT OR IGNORE INTO users VALUES('admin','admin123','admin')");

            // Default User
            stmt.execute("INSERT OR IGNORE INTO users VALUES('user','user123','user')");

            conn.close();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}