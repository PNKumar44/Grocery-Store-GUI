package com.balajikirana;

import com.balajikirana.controller.StoreController;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.Scene;
import javafx.stage.StageStyle;
import javafx.stage.Stage;

import java.io.IOException;
import com.balajikirana.service.InventoryService;
import com.balajikirana.service.SalesService;


public class App extends Application {

private InventoryService inventoryService;
private SalesService salesService;
private Stage splashStage;

    @Override
    public void start(Stage primaryStage) throws IOException {
        showSplashScreen();

          // Create a background task for heavy initialization
        Task<Parent> loadTask = new Task<>() {
            @Override
            protected Parent call() throws Exception {
                // --- Simulate some loading time and update progress ---
                updateProgress(0, 100);
                updateMessage("Loading Inventory...");
                inventoryService = new InventoryService();
                Thread.sleep(400); // Simulate work


        updateProgress(33, 100);
                updateMessage("Loading Sales Data...");
                salesService = new SalesService();
                Thread.sleep(400); // Simulate work

                updateProgress(66, 100);
                updateMessage("Loading Main Window...");
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/StoreView.fxml"));
                Parent root = loader.load();



        StoreController controller = loader.getController();
                controller.setInventoryService(inventoryService);
                controller.setSalesService(salesService);
                Thread.sleep(400); // Simulate work


        updateProgress(100, 100);
                updateMessage("Done!");
                return root;
            }
        };

        // Bind progress bar to task progress
        ProgressBar progressBar = (ProgressBar) splashStage.getScene().getRoot().lookup("#progressBar");
        progressBar.progressProperty().bind(loadTask.progressProperty());

        loadTask.setOnSucceeded(event -> {
            splashStage.hide(); // Hide splash screen
            Parent root = loadTask.getValue();

            // Setup and show the main stage
            Scene scene = new Scene(root);
            primaryStage.setTitle("Balaji Kirana Stores");
            scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
            primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/icon.png")));
            primaryStage.setScene(scene);
            primaryStage.show();
        });

        loadTask.setOnFailed(event -> {
            // Handle any errors during loading
            loadTask.getException().printStackTrace();
            // You could show an error alert here and close the app
        });

        new Thread(loadTask).start();
    }

    private void showSplashScreen() throws IOException {
        FXMLLoader splashLoader = new FXMLLoader(getClass().getResource("/view/SplashView.fxml"));
        Parent splashLayout = splashLoader.load();
        Scene splashScene = new Scene(splashLayout);

        splashStage = new Stage();
        splashStage.initStyle(StageStyle.UNDECORATED); // No window borders
        splashStage.setScene(splashScene);
        splashStage.show();
    }


    @Override
    public void stop() {
        // This method is called when the application is closed
        // Ensure services are not null if app closes during splash screen
        if (inventoryService != null) {
            inventoryService.saveInventory();
        }
        if (salesService != null) {
            salesService.saveSales();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}