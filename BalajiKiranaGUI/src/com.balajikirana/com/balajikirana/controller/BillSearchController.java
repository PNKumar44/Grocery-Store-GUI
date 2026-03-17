package com.balajikirana.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.stream.Collectors;

public class BillSearchController {

    @FXML
    private TextField searchField;
    @FXML
    private ListView<String> receiptsListView;
    @FXML
    private Button viewButton;

    private final ObservableList<String> allReceipts = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        loadAllReceipts();
        receiptsListView.setItems(allReceipts);

        // Disable the view button initially
        viewButton.setDisable(true);

        // Enable view button only when an item is selected
        receiptsListView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            viewButton.setDisable(newSelection == null);
        });

        // Add a listener to the search field to filter receipts
        searchField.textProperty().addListener((obs, oldText, newText) -> {
            filterReceipts(newText);
        });
    }

    private void loadAllReceipts() {
        File receiptsDir = new File("receipts");
        if (receiptsDir.exists() && receiptsDir.isDirectory()) {
            File[] files = receiptsDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".txt"));
            if (files != null) {
                allReceipts.setAll(Arrays.stream(files)
                        .map(File::getName)
                        .sorted()
                        .collect(Collectors.toList()));
            }
        }
    }

    private void filterReceipts(String query) {
        if (query == null || query.isBlank()) {
            receiptsListView.setItems(allReceipts);
        } else {
            ObservableList<String> filteredReceipts = allReceipts.stream()
                    .filter(fileName -> fileName.toLowerCase().contains(query.toLowerCase()))
                    .collect(Collectors.toCollection(FXCollections::observableArrayList));
            receiptsListView.setItems(filteredReceipts);
        }
    }

    @FXML
    private void handleViewReceipt() {
        String selectedFile = receiptsListView.getSelectionModel().getSelectedItem();
        if (selectedFile == null) {
            return;
        }

        try {
            Path filePath = Paths.get("receipts", selectedFile);
            String content = Files.readString(filePath);

            // Reuse the BillPreview dialog to show the content
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/BillPreview.fxml"));
            Parent root = loader.load();

            BillPreviewController previewController = loader.getController();
            previewController.setBillText(content);

            Stage previewStage = new Stage();
            previewStage.setTitle("Viewing: " + selectedFile);
            previewStage.initModality(Modality.WINDOW_MODAL);
            previewStage.initOwner(searchField.getScene().getWindow());
            previewStage.setScene(new Scene(root));
            previewStage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Could not read or display the selected bill.");
        }
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) searchField.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
