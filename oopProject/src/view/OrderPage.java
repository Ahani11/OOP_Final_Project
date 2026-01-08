package view;

import controller.MenuController;
import controller.OrderController;
import model.Menu;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class OrderPage extends JFrame {
    private User currentUser;
    private JComboBox<String> menuDropdown;
    private JTextField quantityField;
    private JTextArea orderSummary;
    private JTextField paymentField, pointsUsedField;
    private JButton addItemButton, removeItemButton, checkoutButton;
    private JLabel totalPriceLabel, changeLabel;
    private double totalPrice = 0;
    private LinkedHashMap<Integer, Integer> selectedItems = new LinkedHashMap<>();
    private ArrayList<Menu> menuItems;

    public OrderPage(User user) {
        this.currentUser = user;
        setTitle("Place Order");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // **Fetch Menu Items**
        menuItems = MenuController.getAvailableMenuItems();
        menuDropdown = new JComboBox<>();
        for (Menu item : menuItems) {
            menuDropdown.addItem(item.getItemName() + " - RM" + item.getPrice());
        }

        // **Selection Panel**
        JPanel selectionPanel = new JPanel(new GridLayout(3, 2));
        selectionPanel.add(new JLabel("Select Item:"));
        selectionPanel.add(menuDropdown);
        selectionPanel.add(new JLabel("Enter Quantity:"));
        quantityField = new JTextField();
        selectionPanel.add(quantityField);

        addItemButton = new JButton("Add Item");
        removeItemButton = new JButton("Remove Last Item"); // ✅ FIXED Remove Button

        selectionPanel.add(addItemButton);
        selectionPanel.add(removeItemButton);
        add(selectionPanel, BorderLayout.NORTH);

        // **Order Summary**
        orderSummary = new JTextArea();
        orderSummary.setEditable(false);
        add(new JScrollPane(orderSummary), BorderLayout.CENTER);

        // **Payment Panel**
        JPanel paymentPanel = new JPanel(new GridLayout(4, 2));

        paymentPanel.add(new JLabel("Points to Redeem:"));
        pointsUsedField = new JTextField();
        paymentPanel.add(pointsUsedField);

        paymentPanel.add(new JLabel("Amount Paying (RM):"));
        paymentField = new JTextField();
        paymentPanel.add(paymentField);

        totalPriceLabel = new JLabel("Total: RM 0.00");
        paymentPanel.add(totalPriceLabel);

        changeLabel = new JLabel("Change: RM 0.00");
        paymentPanel.add(changeLabel);

        checkoutButton = new JButton("Proceed to Payment");
        paymentPanel.add(checkoutButton);

        add(paymentPanel, BorderLayout.SOUTH);

        // **Add Item Action**
        addItemButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int selectedIndex = menuDropdown.getSelectedIndex();
                    if (selectedIndex < 0) throw new IllegalArgumentException("Please select an item.");

                    int quantity = Integer.parseInt(quantityField.getText().trim());
                    if (quantity <= 0) throw new IllegalArgumentException("Quantity must be at least 1.");

                    Menu selectedItem = menuItems.get(selectedIndex);
                    selectedItems.put(selectedItem.getMenuId(), quantity);
                    totalPrice += selectedItem.getPrice() * quantity;

                    orderSummary.append(quantity + "x " + selectedItem.getItemName() + " - RM" + (selectedItem.getPrice() * quantity) + "\n");
                    totalPriceLabel.setText("Total: RM " + String.format("%.2f", totalPrice));
                    quantityField.setText("");

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Enter a valid quantity!", "Error", JOptionPane.ERROR_MESSAGE);
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // **Remove Last Item Action**
        removeItemButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (selectedItems.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "No items to remove!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try {
                    // **Remove the last added item**
                    int lastKey = (int) selectedItems.keySet().toArray()[selectedItems.size() - 1];
                    int quantity = selectedItems.get(lastKey);
                    Menu selectedItem = getItemById(lastKey);

                    if (selectedItem == null) {
                        JOptionPane.showMessageDialog(null, "Item not found!", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    // **Update total price**
                    totalPrice -= selectedItem.getPrice() * quantity;
                    selectedItems.remove(lastKey);

                    // **Update order summary**
                    String[] lines = orderSummary.getText().split("\n");
                    StringBuilder newSummary = new StringBuilder();
                    for (int i = 0; i < lines.length - 1; i++) {
                        newSummary.append(lines[i]).append("\n");
                    }
                    orderSummary.setText(newSummary.toString());

                    totalPriceLabel.setText("Total: RM " + String.format("%.2f", totalPrice));

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Error removing item!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // **Checkout Action**
        checkoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    if (selectedItems.isEmpty()) throw new IllegalArgumentException("You must add at least one item before proceeding.");

                    int pointsUsed = Integer.parseInt(pointsUsedField.getText());
                    double payment = Double.parseDouble(paymentField.getText());

                    if (pointsUsed > currentUser.getPoints()) throw new IllegalArgumentException("Not enough points available to redeem.");
                    
                    double finalAmount = totalPrice - pointsUsed;
                    
                    if (payment < finalAmount) throw new IllegalArgumentException("Insufficient funds! You must pay at least RM " + finalAmount);

                    double change = payment - finalAmount; // Calculate change

                    int orderId = OrderController.placeOrder(currentUser.getUserId(), totalPrice, pointsUsed, selectedItems);
                    if (orderId != -1) {
                        JOptionPane.showMessageDialog(null, "Order Placed Successfully!\nChange: RM " + change, "Order Confirmation", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                    } else {
                        throw new Exception("Order placement failed due to a system error.");
                    }

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Invalid input! Please enter valid numbers.", "Error", JOptionPane.ERROR_MESSAGE);
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Unexpected error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        setVisible(true);
    }

    // **Find Menu Item by ID**
    private Menu getItemById(int id) {
        for (Menu item : menuItems) {
            if (item.getMenuId() == id) {
                return item;
            }
        }
        return null;
    }
}
