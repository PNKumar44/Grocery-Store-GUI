package com.balajikirana.model;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

/**
 * Represents a product with properties suitable for JavaFX table binding.
 * The stock is now a mutable property.
 */
public class Product implements Serializable {
    private transient IntegerProperty id;
    private transient StringProperty name;
    private transient DoubleProperty price;
    private transient IntegerProperty stock;


    public Product(int id, String name, double price, int stock) {
        this.id = new SimpleIntegerProperty(id);
        this.name = new SimpleStringProperty(name);
        this.price = new SimpleDoubleProperty(price);
        this.stock = new SimpleIntegerProperty(stock);
    }

    // --- Getters for values ---
    public int getId() { return id.get(); }
    public String getName() { return name.get(); }
    public double getPrice() { return price.get(); }
    public int getStock() { return stock.get(); }

    // --- Setters for values ---
    public void setName(String value) { name.set(value); }
    public void setPrice(double value) { price.set(value); }
    public void setStock(int value) { stock.set(value); }

    // --- Getters for JavaFX properties ---
    public IntegerProperty idProperty() { return id; }
    public StringProperty nameProperty() { return name; }
    public DoubleProperty priceProperty() { return price; }
    public IntegerProperty stockProperty() { return stock; }

    // --- Custom Serialization Logic ---

    private void writeObject(ObjectOutputStream s) throws IOException {
        s.defaultWriteObject(); // This is good practice
        // Write the underlying values of the properties
        s.writeInt(getId());
        s.writeUTF(getName());
        s.writeDouble(getPrice());
        s.writeInt(getStock());
    }

    private void readObject(ObjectInputStream s) throws IOException, ClassNotFoundException {
        s.defaultReadObject(); // This is good practice
        // Read the values and re-initialize the transient properties
        int idVal = s.readInt();
        String nameVal = s.readUTF();
        double priceVal = s.readDouble();
        int stockVal = s.readInt();

        this.id = new SimpleIntegerProperty(idVal);
        this.name = new SimpleStringProperty(nameVal);
        this.price = new SimpleDoubleProperty(priceVal);
        this.stock = new SimpleIntegerProperty(stockVal);
    }
}