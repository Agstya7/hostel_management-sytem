import java.sql.*;

public class DB {
    // XAMPP default: user root, khali password
    static final String URL = "jdbc:mysql://localhost:3306/hostel_db";
    static final String USER = "root", PASS = "";

    static Connection open() throws SQLException {
        Connection c = DriverManager.getConnection(URL, USER, PASS);
        try (Statement s = c.createStatement()) {
            // galat number/date save hone se rokta hai
            s.execute("SET sql_mode='STRICT_ALL_TABLES,NO_ZERO_DATE,NO_ZERO_IN_DATE'");
        }
        return c;
    }

    static int run(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) p.setObject(i + 1, args[i]);
            return p.executeUpdate();
        }
    }

    static int number(Connection c, String sql, Object arg) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setObject(1, arg);
            try (ResultSet r = p.executeQuery()) { return r.next() ? r.getInt(1) : 0; }
        }
    }
}
