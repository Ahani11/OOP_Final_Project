package view;

import controller.MenuController;
import model.Menu;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class AdminPanel extends JFrame {
    private JButton addMenuButton, deleteMenuButton, restoreMenuButton, backButton;
    private DefaultListModel<String> listModel;
    private JList<String> menuList;

    public AdminPanel() {
        setTitle("Admin Panel - Manage Menu");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // **Menu List Panel**
        listModel = new DefaultListModel<>();
        menuList = new JList<>(listModel); // Initialize menuList before calling updateMenuList
        add(new JScrollPane(menuList), BorderLayout.CENTER);
        
        updateMenuList(); // Fetch menu items

        // **Buttons Panel**
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(1, 4, 10, 10));

        addMenuButton = new JButton("Add New Item");
        deleteMenuButton = new JButton("Delete Item");
        restoreMenuButton = new JButton("Restore Item"); // ✅ Restore Button
        backButton = new JButton("Logout");

        buttonPanel.add(addMenuButton);
        buttonPanel.add(deleteMenuButton);
        buttonPanel.add(restoreMenuButton);
        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // **Add Menu Action**
        addMenuButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String itemName = JOptionPane.showInputDialog("Enter Item Name:");
                    if (itemName == null || itemName.trim().isEmpty()) {
                        JOptionPane.showMessageDialog(null, "Item name cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    double price = Double.parseDouble(JOptionPane.showInputDialog("Enter Price:"));
                    String category = JOptionPane.showInputDialog("Enter Category:");
                    MenuController.addMenuItem(itemName, price, category);
                    JOptionPane.showMessageDialog(null, "Item Added!");
                    updateMenuList(); // Refresh menu list immediately
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Invalid price! Enter a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // **Delete Menu Item Action**
        deleteMenuButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedIndex = menuList.getSelectedIndex();
                if (selectedIndex == -1) {
                    JOptionPane.showMessageDialog(null, "Select an item to delete!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                Menu selectedItem = MenuController.getAllMenuItems().get(selectedIndex);
                if (!selectedItem.isAvailable()) {
                    JOptionPane.showMessageDialog(null, "Item is already deleted!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(null, "Are you sure you want to delete this item?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    MenuController.deleteMenuItem(selectedItem.getMenuId());
                    JOptionPane.showMessageDialog(null, "Item Deleted!");
                    updateMenuList();
                }
            }
        });

        // **Restore Deleted Item Action**
        restoreMenuButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedIndex = menuList.getSelectedIndex();
                if (selectedIndex == -1) {
                    JOptionPane.showMessageDialog(null, "Select a deleted item to restore!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                Menu selectedItem = MenuController.getAllMenuItems().get(selectedIndex);
                if (selectedItem.isAvailable()) {
                    JOptionPane.showMessageDialog(null, "Item is already available!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(null, "Restore this item?", "Confirm Restore", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    MenuController.restoreMenuItem(selectedItem.getMenuId());
                    JOptionPane.showMessageDialog(null, "Item Restored!");
                    updateMenuList();
                }
            }
        });

        // **Back Button (Logout)**
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new LoginPage();
            }
        });

        setVisible(true);
    }

    // **Fetch & Update Menu List**
    private void updateMenuList() {
        if (menuList == null) return; // Prevent NullPointerException
        listModel.clear();
        ArrayList<Menu> menuItems = MenuController.getAllMenuItems(); // ✅ Fetch all items, including deleted ones
        for (Menu item : menuItems) {
            String status = item.isAvailable() ? "" : " (Deleted)";
            listModel.addElement(item.getItemName() + " - RM" + item.getPrice() + status);
        }
        menuList.setModel(listModel);
    }
}
