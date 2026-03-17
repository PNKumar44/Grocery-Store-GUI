package com.balajikirana.service;

import com.balajikirana.model.Product;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.*;
import java.util.List;

/**
 * Manages the product inventory.
 * This service acts as a single source of truth for all product data,
 * separating data management logic from the UI controller. It uses Java's
 * native serialization to persist data.
 */
public class InventoryService {

    private static final String INVENTORY_FILE = "inventory.dat";
    private final ObservableList<Product> productList = FXCollections.observableArrayList();
    private int nextProductId = 1;
    


    public InventoryService() {
        // Load inventory from file, or load defaults if file doesn't exist
        loadInventory();
    }

    public ObservableList<Product> getProducts() {
        return productList;
    }

    public void addProduct(String name, double price, int stock) {
        productList.add(new Product(nextProductId++, name, price, stock));
    }

    public void deleteProduct(Product product) {
        if (product != null) {
            productList.remove(product);
        }
    }


    private void loadInitialProducts() {
        addProduct("Parle-G Biscuit", 10.00, 100);
        addProduct("Lays Chips", 20.00, 50);
        addProduct("Sugar (1kg)", 45.00, 80);
        addProduct("Milk (1L)", 55.00, 40);
    }

    private void loadInventory() {
        File inventoryFile = new File(INVENTORY_FILE);
        if (!inventoryFile.exists()) {
            System.out.println("Inventory file not found. Loading default products.");
            loadInitialProducts();
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(inventoryFile))) {
            @SuppressWarnings("unchecked")
            List<Product> loadedProducts = (List<Product>) ois.readObject();

            if (loadedProducts != null && !loadedProducts.isEmpty()) {
                productList.setAll(loadedProducts);
                // Set the next product ID to be one higher than the max ID in the loaded list
                nextProductId = productList.stream()
                                           .mapToInt(Product::getId)
                                           .max()
                                           .orElse(0) + 1;
            } else {
                // File exists but is empty
                System.out.println("Inventory file is empty. Loading default products.");
                loadInitialProducts();
            }
        } catch (IOException | ClassNotFoundException e) {
            // Catches file read errors, casting errors, or if the file is corrupt
            System.err.println("Could not read inventory file. It might be corrupt. Loading default products. Error: " + e.getMessage());
            loadInitialProducts();
        }
    }

    public void saveInventory() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(INVENTORY_FILE))) {
            oos.writeObject(new java.util.ArrayList<>(productList));
            System.out.println("Inventory successfully saved to " + INVENTORY_FILE);
        } catch (IOException e) {
            System.err.println("Error saving inventory to file.");
            e.printStackTrace();
        }
    }
}
