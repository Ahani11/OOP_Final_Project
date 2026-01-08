package controller;

import database.DBConnection;
import model.Menu;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class MenuController {

    // Fetch All Menu Items
	// Fetch all available menu items (for customers)
	public static ArrayList<Menu> getAvailableMenuItems() {
	    ArrayList<Menu> menuList = new ArrayList<>();
	    try {
	        Connection conn = DBConnection.doConnection();
	        String query = "SELECT * FROM menu WHERE is_available = true"; // Only active items
	        PreparedStatement stmt = conn.prepareStatement(query);
	        ResultSet rs = stmt.executeQuery();

	        while (rs.next()) {
	            menuList.add(new Menu(
	                rs.getInt("menu_id"),
	                rs.getString("item_name"),
	                rs.getDouble("price"),
	                rs.getString("category"),
	                rs.getBoolean("is_available")
	            ));
	        }
	        conn.close();
	    } catch (SQLException | ClassNotFoundException e) {
	        e.printStackTrace();
	    }
	    return menuList;
	}

	// Fetch all menu items, including deleted ones (for admin)
	public static ArrayList<Menu> getAllMenuItems() {
	    ArrayList<Menu> menuList = new ArrayList<>();
	    try {
	        Connection conn = DBConnection.doConnection();
	        String query = "SELECT * FROM menu"; // Fetch all items, including deleted
	        PreparedStatement stmt = conn.prepareStatement(query);
	        ResultSet rs = stmt.executeQuery();

	        while (rs.next()) {
	            menuList.add(new Menu(
	                rs.getInt("menu_id"),
	                rs.getString("item_name"),
	                rs.getDouble("price"),
	                rs.getString("category"),
	                rs.getBoolean("is_available")
	            ));
	        }
	        conn.close();
	    } catch (SQLException | ClassNotFoundException e) {
	        e.printStackTrace();
	    }
	    return menuList;
	}



    // Add New Menu Item
    public static void addMenuItem(String itemName, double price, String category) {
        try {
            Connection conn = DBConnection.doConnection();
            String query = "INSERT INTO menu (item_name, price, category, is_available) VALUES (?, ?, ?, true)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, itemName);
            stmt.setDouble(2, price);
            stmt.setString(3, category);
            stmt.executeUpdate();
            conn.close();
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
    
    public static void restoreMenuItem(int menuId) {
        try {
            Connection conn = DBConnection.doConnection();
            String query = "UPDATE menu SET is_available = true WHERE menu_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, menuId);
            stmt.executeUpdate();
            conn.close();
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    // Update Menu Item
    public static void updateMenuItem(int menuId, String itemName, double price, String category, boolean isAvailable) {
        try {
            Connection conn = DBConnection.doConnection();
            String query = "UPDATE menu SET item_name = ?, price = ?, category = ?, is_available = ? WHERE menu_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, itemName);
            stmt.setDouble(2, price);
            stmt.setString(3, category);
            stmt.setBoolean(4, isAvailable);
            stmt.setInt(5, menuId);
            stmt.executeUpdate();
            conn.close();
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    // Delete Menu Item (Soft Delete)
    public static void deleteMenuItem(int menuId) {
        try {
            Connection conn = DBConnection.doConnection();
            String query = "UPDATE menu SET is_available = false WHERE menu_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, menuId);
            stmt.executeUpdate();
            conn.close();
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}
