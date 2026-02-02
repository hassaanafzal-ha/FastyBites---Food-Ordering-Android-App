package com.example.fastybites2;
import java.io.Serializable;

public class FoodItem implements Serializable {
    private int imageResId;
    private String name;
    private double price;
    private int quantity;
    private boolean selected;
    public FoodItem(int imageResId, String name, double price) {
        this.imageResId = imageResId;
        this.name = name;
        this.price = price;
        this.quantity = 0;
    }

    public int getImageResId() { return imageResId; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }

    public void setQuantity(int quantity) { this.quantity = quantity; }

    public void increment() { this.quantity++; }
    public void decrement() { if (this.quantity > 0) this.quantity--; }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }
    public double subtotal() { return this.quantity * this.price; }
}
