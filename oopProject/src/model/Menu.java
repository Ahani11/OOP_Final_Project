package model;

public class Menu {
    private int menuId;
    private String itemName;
    private double price;
    private String category;
    private boolean isAvailable;

    // Constructor
    public Menu(int menuId, String itemName, double price, String category, boolean isAvailable) {
        this.menuId = menuId;
        this.itemName = itemName;
        this.price = price;
        this.category = category;
        this.isAvailable = isAvailable;
    }

    // Getters and Setters
    public int getMenuId() { return menuId; }
    public void setMenuId(int menuId) { this.menuId = menuId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean isAvailable) { this.isAvailable = isAvailable; }
}
