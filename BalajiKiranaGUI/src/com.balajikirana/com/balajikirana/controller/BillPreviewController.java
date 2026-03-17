package com.balajikirana.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.print.Printer;
import javafx.print.PrinterJob;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BillPreviewController {

    @FXML
    private TextArea billTextArea;

    @FXML
    private Button saveButton;

    @FXML
    private Button printButton;

    @FXML
    private Button closeButton;


    public void setBillText(String text) {
        billTextArea.setText(text);
    }

    @FXML
    private void handleSaveToFile() {
       FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Bill As...");
        fileChooser.setInitialFileName("receipt.txt");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));

        File file = fileChooser.showSaveDialog(billTextArea.getScene().getWindow());

            if (file != null) {
            try (PrintWriter out = new PrintWriter(file)) {
                out.println(billTextArea.getText());
                showAlert("Bill Saved", "Receipt has been saved to " + file.getName());
            } catch (IOException e) {
                showAlert("Error", "Could not save the bill to the file.");
                e.printStackTrace();
            } 
        }      
    }

    @FXML
    private void handlePrint() {
        // Create a printable node from the text area's content.
        // Using a Text node with a monospaced font ensures alignment is preserved.
        Text printableText = new Text(billTextArea.getText());
        printableText.setFont(Font.font("Monospaced", 10));

        // Create a printer job for the default printer
        PrinterJob job = PrinterJob.createPrinterJob();

        if (job == null) {
            showAlert("Printing Error", "Could not create a printer job. Please check your printer setup.");
            return;
        }

        // Show the print dialog to the user.
        boolean proceed = job.showPrintDialog(billTextArea.getScene().getWindow());

        if (proceed) {
            // If the user confirms, print the node.
            boolean printed = job.printPage(printableText);
            if (printed) {
                showAlert("Printing", "The bill has been sent to the printer.");
                job.endJob();
                printButton.setDisable(true); // Prevent printing the same bill twice
            } else {
                showAlert("Printing Error", "The print job failed.");
            }
        }
    }

    
    @FXML
    private void handleClose() {
        Stage stage = (Stage) billTextArea.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

