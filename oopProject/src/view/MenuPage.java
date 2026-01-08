package view;

import controller.MenuController;
import model.Menu;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class MenuPage extends JFrame {
    private User currentUser;
    private JList<String> menuList;
    private JButton orderButton;

    public MenuPage(User user) {
        this.currentUser = user;
        setTitle("Restaurant Menu");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Background Panel with Gradient
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(45, 78, 255); // Blue shade
                Color color2 = new Color(100, 168, 255); // Lighter blue
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        backgroundPanel.setLayout(new BorderLayout());
        add(backgroundPanel, BorderLayout.CENTER);

        // Title Label
        JLabel titleLabel = new JLabel("Restaurant Menu", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        backgroundPanel.add(titleLabel, BorderLayout.NORTH);

        // Fetch Menu Items
        ArrayList<Menu> menuItems = MenuController.getAvailableMenuItems();
        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (Menu item : menuItems) {
            listModel.addElement(item.getItemName() + " - RM" + item.getPrice());
        }
        menuList = new JList<>(listModel);
        menuList.setFont(new Font("Arial", Font.PLAIN, 16));
        menuList.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
        JScrollPane scrollPane = new JScrollPane(menuList);
        backgroundPanel.add(scrollPane, BorderLayout.CENTER);

        // Order Button
        orderButton = new JButton("Place Order");
        orderButton.setFont(new Font("Arial", Font.BOLD, 14));
        orderButton.setBackground(new Color(255, 69, 0)); // Orange button
        orderButton.setForeground(Color.WHITE);
        orderButton.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        orderButton.setFocusPainted(false);

        // Hover Effect
        orderButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                orderButton.setBackground(new Color(220, 50, 0));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                orderButton.setBackground(new Color(255, 69, 0));
            }
        });

        backgroundPanel.add(orderButton, BorderLayout.SOUTH);

        // Order Action
        orderButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new OrderPage(currentUser);
                dispose();
            }
        });

        setVisible(true);
    }
}
