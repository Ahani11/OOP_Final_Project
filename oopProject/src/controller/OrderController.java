package controller;

import database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

public class OrderController {

    // Place New Order with Multiple Items
    public static int placeOrder(int userId, double totalPrice, int pointsUsed, Map<Integer, Integer> selectedItems) {
        int orderId = -1;
        try {
            Connection conn = DBConnection.doConnection();
            int pointsEarned = (int) (totalPrice / 10);
            int currentPoints = getUserPoints(userId);

            if (pointsUsed > currentPoints) {
                throw new IllegalArgumentException("Not enough points available to redeem.");
            }

            // Insert Order
            String query = "INSERT INTO orders (user_id, total_price, points_earned, points_used, status, order_date) VALUES (?, ?, ?, ?, 'Completed', NOW())";
            PreparedStatement stmt = conn.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, userId);
            stmt.setDouble(2, totalPrice);
            stmt.setInt(3, pointsEarned);
            stmt.setInt(4, pointsUsed);
            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                orderId = rs.getInt(1);
            }

            // Insert Order Details
            for (Map.Entry<Integer, Integer> entry : selectedItems.entrySet()) {
                int menuId = entry.getKey();
                int quantity = entry.getValue();
                double subtotal = getItemPrice(menuId) * quantity;

                String orderDetailsQuery = "INSERT INTO order_details (order_id, menu_id, quantity, subtotal) VALUES (?, ?, ?, ?)";
                PreparedStatement detailsStmt = conn.prepareStatement(orderDetailsQuery);
                detailsStmt.setInt(1, orderId);
                detailsStmt.setInt(2, menuId);
                detailsStmt.setInt(3, quantity);
                detailsStmt.setDouble(4, subtotal);
                detailsStmt.executeUpdate();
            }

            // Update User Points
            int updatedPoints = currentPoints + pointsEarned - pointsUsed;
            UserController.updateUserPoints(userId, updatedPoints);

            conn.close();
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return orderId;
    }

    // Get Item Price
    private static double getItemPrice(int menuId) throws SQLException, ClassNotFoundException {
        Connection conn = DBConnection.doConnection();
        String query = "SELECT price FROM menu WHERE menu_id = ?";
        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setInt(1, menuId);
        ResultSet rs = stmt.executeQuery();
        double price = rs.next() ? rs.getDouble("price") : 0;
        conn.close();
        return price;
    }

    // Get User Points
    public static int getUserPoints(int userId) {
        int points = 0;
        try {
            Connection conn = DBConnection.doConnection();
            String query = "SELECT points FROM users WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                points = rs.getInt("points");
            }
            conn.close();
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return points;
    }
}
