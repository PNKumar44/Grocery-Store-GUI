package com.balajikirana.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.SimpleIntegerProperty;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

/**
 * Represents a single item within a customer's order (bill).
 * It links a Product with the quantity being purchased.
 */
public class OrderItem implements Serializable {
    private final Product product;
    private transient IntegerProperty quantity;
    private transient DoubleProperty discount;
    private transient ReadOnlyDoubleWrapper subtotal;


    public OrderItem(Product product, int quantity) {
        this.product = product;
        this.quantity = new SimpleIntegerProperty(quantity);
        this.discount = new SimpleDoubleProperty(0.0);

        // The subtotal property will automatically update if the quantity or product price changes.
        this.subtotal = new ReadOnlyDoubleWrapper();
       this.subtotal.bind(this.quantity.multiply(product.priceProperty()).subtract(this.discount));
    }

    public Product getProduct() {
        return product;
    }

    // --- Quantity Property ---
    public int getQuantity() {
        return quantity.get();
    }

    public void setQuantity(int value) {
        quantity.set(value);
    }

    public IntegerProperty quantityProperty() {
        return quantity;
    }

    // --- Discount Property ---
    public double getDiscount() {
        return discount.get();
    }

    public void setDiscount(double value) {
        this.discount.set(value);
    }

    public DoubleProperty discountProperty() { return discount; }

    /**
     * Calculates the subtotal for this line item.
     * @return The total price (product.price * quantity).
     */
    // --- Subtotal Property (Read-Only) ---
    public double getSubtotal() {
        return subtotal.get();
    }

    public ReadOnlyDoubleProperty subtotalProperty() {
        return subtotal.getReadOnlyProperty();
    }

    // --- Custom Serialization Logic ---

    private void writeObject(ObjectOutputStream s) throws IOException {
        s.defaultWriteObject();
        s.writeInt(getQuantity());
         s.writeDouble(getDiscount());
    }

    private void readObject(ObjectInputStream s) throws IOException, ClassNotFoundException {
        s.defaultReadObject();
        int quantityVal = s.readInt();
        double discountVal = s.readDouble();

        this.quantity = new SimpleIntegerProperty(quantityVal);
        this.discount = new SimpleDoubleProperty(discountVal);
        this.subtotal = new ReadOnlyDoubleWrapper();
        this.subtotal.bind(this.quantity.multiply(this.product.priceProperty()).subtract(this.discount));
    }
}