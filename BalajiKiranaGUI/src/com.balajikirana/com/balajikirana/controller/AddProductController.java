package com.balajikirana.controller;

import com.balajikirana.service.InventoryService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class AddProductController {

    @FXML private TextField nameField;
    @FXML private TextField priceField;
    @FXML private TextField stockField;

    private InventoryService inventoryService;
    private Stage dialogStage;

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setInventoryService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @FXML
    private void handleSave() {
        String name = nameField.getText().trim();
        String priceText = priceField.getText().trim();
        String stockText = stockField.getText().trim();

        // Use a StringBuilder to collect all validation errors
        StringBuilder errorMessage = new StringBuilder();

        if (name.isEmpty()) {
            errorMessage.append("Product name is required.\n");
        }

        double price = 0;
        if (priceText.isEmpty()) {
            errorMessage.append("Price is required.\n");
        } else {
            try {
                price = Double.parseDouble(priceText);
                if (price < 0) {
                    errorMessage.append("Price cannot be negative.\n");
                }
            } catch (NumberFormatException e) {
                errorMessage.append("Price must be a valid number (e.g., 10.50).\n");
            }
        }

        int stock = 0;
        if (stockText.isEmpty()) {
            errorMessage.append("Stock is required.\n");
        } else {
            try {
                stock = Integer.parseInt(stockText);
                if (stock < 0) {
                    errorMessage.append("Stock cannot be negative.\n");
                }
            } catch (NumberFormatException e) {
                errorMessage.append("Stock must be a valid whole number (e.g., 100).\n");
            }
        }

        if (errorMessage.length() > 0) {
            showAlert("Validation Error", errorMessage.toString());
            return;
        }

        // If we reach here, validation passed
        inventoryService.addProduct(name, price, stock);
        dialogStage.close();
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    private void showAlert(String title, String message) {
        // Use a more appropriate alert type for errors
        Alert.AlertType alertType = title.toLowerCase().contains("error") ? Alert.AlertType.ERROR : Alert.AlertType.INFORMATION;
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
