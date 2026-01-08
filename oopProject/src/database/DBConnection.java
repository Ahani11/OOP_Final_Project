package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    static Connection conn = null;

    public static Connection doConnection() throws ClassNotFoundException, SQLException {
        Class.forName("com.mysql.cj.jdbc.Driver"); // Use the correct MySQL driver

        conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/restaurant_system?useSSL=false&serverTimezone=UTC",
            "root", // Change if you have a MySQL password
            ""
        );
        return conn;
    }

    public static void main(String[] args) {
        try {
            System.out.println(DBConnection.doConnection()); // Test connection
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
    }
}
