package com.balajikirana.controller;

import javafx.application.Platform;
import com.balajikirana.model.CustomerInfo;
import com.balajikirana.service.InventoryService;
import com.balajikirana.service.SalesService;
import com.balajikirana.model.OrderItem;
import com.balajikirana.model.Product;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.stage.Modality;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.converter.DoubleStringConverter;
import javafx.util.converter.IntegerStringConverter;
import java.awt.Desktop;
import java.io.File;
import java.io.PrintWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import com.balajikirana.controller.BillPreviewController;
import com.balajikirana.model.SaleRecord;


public class StoreController {

    private static final int RECEIPT_WIDTH = 42;
    private static final String line = "-".repeat(RECEIPT_WIDTH) + "\n";
    private static final String doubleLine = "=".repeat(RECEIPT_WIDTH) + "\n";

    // --- Product Inventory UI Elements ---
    @FXML private TableView<Product> productTable;
    @FXML private TableColumn<Product, Integer> colProductId;
    @FXML private TableColumn<Product, String> colProductName;
    @FXML private TableColumn<Product, Double> colProductPrice;
    @FXML private TableColumn<Product, Integer> colProductStock;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> stockFilterComboBox;
    @FXML private TextField quantityField;

    // --- Current Bill UI Elements ---
    @FXML private TableView<OrderItem> billTable;
    @FXML private TableColumn<OrderItem, String> colBillItemName;
    @FXML private TableColumn<OrderItem, Integer> colBillItemQty;
    @FXML private TableColumn<OrderItem, Double> colBillItemDiscount;
    @FXML private TableColumn<OrderItem, Double> colBillItemSubtotal;
    @FXML private TextField totalDiscountField;
    @FXML private Label subtotalLabel;
    @FXML private Label discountLabel;
    @FXML private Label totalLabel;

    // --- Dashboard UI Elements ---
    @FXML private Label totalProductsLabel;
    @FXML private Label totalStockLabel;
    @FXML private Label inventoryValueLabel;
    @FXML private Label todaySalesLabel;

    private InventoryService inventoryService;
    private SalesService salesService;
    private final ObservableList<OrderItem> billList = FXCollections.observableArrayList();

     public void setSalesService(SalesService salesService) {
        this.salesService = salesService;
    }

    public void setInventoryService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
        // Wrap the master product list in a FilteredList.
        FilteredList<Product> filteredData = new FilteredList<>(this.inventoryService.getProducts(), p -> true);

        // Initialize the stock filter ComboBox
        stockFilterComboBox.setItems(FXCollections.observableArrayList(
                "All Products",
                "In Stock Only",
                "Out of Stock Only"
        ));
        stockFilterComboBox.getSelectionModel().select("All Products"); // Default selection

        // Add listeners to both the search field and the ComboBox to trigger the filter update
        searchField.textProperty().addListener((obs, oldVal, newVal) -> updateFilter(filteredData));
        stockFilterComboBox.valueProperty().addListener((obs, oldVal, newVal) -> updateFilter(filteredData));


        productTable.setItems(filteredData); // Bind the table to the filtered list
        // Add a listener to the master product list to update dashboard stats
        this.inventoryService.getProducts().addListener((javafx.collections.ListChangeListener.Change<? extends Product> c) -> {
            updateDashboardStats();
        });
        updateDashboardStats(); // Calculate initial stats
        updateSalesDashboard(); // Calculate initial sales
    }
    
    
    private void updateFilter(FilteredList<Product> filteredData) {
        String searchQuery = searchField.getText();
       String stockFilter = stockFilterComboBox.getSelectionModel().getSelectedItem();

        filteredData.setPredicate(product -> {
            // Search filter logic
            boolean searchMatch = true;
            if (searchQuery != null && !searchQuery.isEmpty()) {
                String lowerCaseFilter = searchQuery.toLowerCase();
                searchMatch = product.getName().toLowerCase().contains(lowerCaseFilter);
            }

            // Stock filter logic
            boolean stockMatch = true; // Default to true (show all)
            if ("In Stock Only".equals(stockFilter)) {
                stockMatch = product.getStock() > 0;
            } else if ("Out of Stock Only".equals(stockFilter)) {
                stockMatch = product.getStock() == 0;
            }

            return searchMatch && stockMatch;
        });
    }

    /**
     * This method is automatically called after the FXML file has been loaded.
     * It's used to initialize the UI components.
     */
    @FXML
    public void initialize() {
        // --- Setup Product Table ---
        colProductId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colProductName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colProductPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colProductStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        

        // Make the inventory table editable
        colProductName.setCellFactory(TextFieldTableCell.forTableColumn());
        colProductName.setOnEditCommit(event -> {
            Product product = event.getRowValue();
            product.setName(event.getNewValue());
        });

        colProductPrice.setCellFactory(TextFieldTableCell.forTableColumn(new DoubleStringConverter()));
        colProductPrice.setOnEditCommit(event -> {
            Product product = event.getRowValue();
            product.setPrice(event.getNewValue());
        });

        colProductStock.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
        colProductStock.setOnEditCommit(event -> {
            Product product = event.getRowValue();
            product.setStock(event.getNewValue());
        });

        // Add a RowFactory to style rows based on stock level
        productTable.setRowFactory(tv -> new TableRow<Product>() {
            @Override
            protected void updateItem(Product item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    getStyleClass().remove("low-stock-row");
                } else if (item.getStock() <= 10) { // Low stock threshold
                    getStyleClass().add("low-stock-row");
                } else {
                    getStyleClass().remove("low-stock-row");
                }
            }
        });

        // --- Setup Bill Table ---
        // Bind columns to the properties in the OrderItem and its nested Product.
        // This is more efficient and leverages the full power of JavaFX properties.
        colBillItemName.setCellValueFactory(cellData -> cellData.getValue().getProduct().nameProperty());
        colBillItemQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colBillItemDiscount.setCellValueFactory(new PropertyValueFactory<>("discount"));

        // --- Make Bill Table Columns Editable ---
        colBillItemDiscount.setCellFactory(TextFieldTableCell.forTableColumn(new DoubleStringConverter()));
        colBillItemDiscount.setOnEditCommit(event -> {
            OrderItem orderItem = event.getRowValue();
            double newDiscount = event.getNewValue() != null ? event.getNewValue() : 0.0;

            // Validation: Discount cannot be negative or more than the item's gross price
            double grossPrice = orderItem.getProduct().getPrice() * orderItem.getQuantity();
            if (newDiscount < 0 || newDiscount > grossPrice) {
                showAlert("Invalid Discount", "Discount must be between 0 and " + String.format("%.2f", grossPrice));
                billTable.refresh(); // Revert the change
                return;
            }
            orderItem.setDiscount(newDiscount);
            updateTotal(); // Recalculate totals after discount change
        });

        // Make the bill table and its quantity column editable
        billTable.setEditable(true);
        colBillItemQty.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
        colBillItemQty.setOnEditCommit(event -> {
            OrderItem orderItem = event.getRowValue();
            int newQuantity = event.getNewValue();

            // If the new quantity is zero or less, ask the user if they want to remove the item.
            if (newQuantity <= 0) {
                Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
                confirmation.setTitle("Remove Item");
                confirmation.setHeaderText("Set quantity to 0 or less?");
                confirmation.setContentText("This will remove the item from the bill. Are you sure?");
                Optional<ButtonType> result = confirmation.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {
                    removeItemFromBill(orderItem);
                } else {
                    billTable.refresh(); // Revert the visual change in the table
                }
                return;
            }

            Product product = orderItem.getProduct();
            int oldQuantity = orderItem.getQuantity();
            int quantityChange = newQuantity - oldQuantity;

            // Check if there is enough stock if the user is increasing the quantity.
            if (quantityChange > 0 && product.getStock() < quantityChange) {
                showAlert("Out of Stock", "Not enough stock available. Only " + product.getStock() + " more items can be added.");
                billTable.refresh(); // Revert the change
                return;
            }

            // Adjust stock and update the order item's quantity.
            product.setStock(product.getStock() - quantityChange);
            orderItem.setQuantity(newQuantity);
        });

        colBillItemSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        billTable.setItems(billList); // Link the table to our bill list

         // Add a listener to the billList to automatically update the total whenever it changes.
        billList.addListener((javafx.collections.ListChangeListener.Change<? extends OrderItem> c) -> updateTotal());

        
        updateTotal(); // Set initial total to ₹0.00
        updateSalesDashboard();
    }

    @FXML
    private void handleApplyTotalDiscount() {
        updateTotal();
    }

    @FXML
    private void handleExit() {
        Platform.exit();
    }

    @FXML
    private void handleSearchBills() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/BillSearchDialog.fxml"));
            Parent page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Search Bills");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(productTable.getScene().getWindow());
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            dialogStage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void handleAbout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/AboutDialog.fxml"));
            Parent page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("About Balaji Kirana Stores");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(productTable.getScene().getWindow());
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            dialogStage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



   @FXML
   private void handleShowAddProductDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/AddProductView.fxml"));
            Parent page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Add New Product");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(productTable.getScene().getWindow());
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            AddProductController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setInventoryService(inventoryService);

            dialogStage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }    

    @FXML
    private void handleAddToCart() {
        Product selectedProduct = productTable.getSelectionModel().getSelectedItem();
        if (selectedProduct == null) {
            showAlert("No Selection", "Please select a product from the inventory table.");
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityField.getText());
            if (quantity <= 0) {
                showAlert("Invalid Quantity", "Quantity must be a positive number.");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert("Invalid Quantity", "Please enter a valid number for quantity.");
            return;
        }

        if (selectedProduct.getStock() < quantity) {
            showAlert("Out of Stock", "Not enough stock available. Only " + selectedProduct.getStock() + " items left.");
            return;
        }

        // Check if the product is already in the bill
        Optional<OrderItem> existingItem = billList.stream()
                .filter(item -> item.getProduct().getId() == selectedProduct.getId())
                .findFirst();

        if (existingItem.isPresent()) {
            // If it exists, just increase the quantity
            OrderItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            // Otherwise, add a new OrderItem to the bill
            billList.add(new OrderItem(selectedProduct, quantity));
        }

        // Decrease stock
        selectedProduct.setStock(selectedProduct.getStock() - quantity);
        
    }

    @FXML
    private void handleFinalizeBill() {
        if (billList.isEmpty()) {
            showAlert("Empty Bill", "There are no items in the bill to finalize.");
            return;
        }
        // 1. Prompt for customer details
        Optional<CustomerInfo> customerInfoOpt = promptForCustomerDetails();
        if (customerInfoOpt.isEmpty()) {
            return; // User cancelled
        }

        CustomerInfo customer = customerInfoOpt.get();

        // 2. Generate a unique bill ID
        String billId = String.valueOf(System.currentTimeMillis());

        // 3. Generate the bill text with customer info and ID
        String billText = generateBillText(billId, customer);


         // Record the sale before generating the bill text
        double totalAmount = billList.stream().mapToDouble(OrderItem::getSubtotal).sum();
        if (totalAmount > 0) {
            salesService.recordSale(totalAmount);
            updateSalesDashboard();
        }

        // Sanitize customer name for use in filename
        String customerNamePart = customer.name().isBlank() ? "guest" : customer.name().trim().replaceAll("[^a-zA-Z0-9.-]", "_");
        String fullFileName = "receipts/bill_" + billId + "_" + customerNamePart + ".txt";


        // 4. Automatically save a copy of the bill
        saveBillToFile(fullFileName, billText);

        try {
            // Load the bill preview FXML from the view package
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/BillPreview.fxml"));
            Parent root = loader.load();

            // Get the controller and pass the bill text to it
            BillPreviewController previewController = loader.getController();
            previewController.setBillText(billText);


            // Create and show the modal stage
            Stage previewStage = new Stage();
            previewStage.setTitle("Bill Preview");
            previewStage.initModality(Modality.APPLICATION_MODAL);
            previewStage.setScene(new Scene(root));
            previewStage.showAndWait(); // This will block until the preview window is closed

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Could not open the bill preview window.");
        }
        
        // Clear the bill for the next customer
        billList.clear();
       
    }

    private Optional<CustomerInfo> promptForCustomerDetails() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/CustomerDetailsDialog.fxml"));
            Parent page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Enter Customer Details");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(productTable.getScene().getWindow());
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            CustomerDetailsController controller = loader.getController();
            controller.setDialogStage(dialogStage);

            dialogStage.showAndWait();

            if (controller.isOkClicked()) {
                return Optional.of(controller.getCustomerInfo());
            }
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Could not open the customer details dialog.");
        }
        return Optional.empty();
    }

    @FXML
    private void handleGenerateSalesReport() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/DateRangeDialog.fxml"));
            Parent page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Select Report Date Range");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(productTable.getScene().getWindow());
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            DateRangeController controller = loader.getController();
            controller.setDialogStage(dialogStage);

            dialogStage.showAndWait();

            if (controller.isGenerateClicked()) {
                LocalDate startDate = controller.getStartDate();
                LocalDate endDate = controller.getEndDate();

                if (startDate == null || endDate == null) {
                    showAlert("Input Error", "Please select both a start and end date.");
                    return;
                }
                if (startDate.isAfter(endDate)) {
                    showAlert("Input Error", "Start date cannot be after end date.");
                    return;
                }

                String reportText = generateSalesReport(startDate, endDate);

                // Reuse BillPreviewController to display the report
                FXMLLoader previewLoader = new FXMLLoader(getClass().getResource("/view/BillPreview.fxml"));
                Parent previewRoot = previewLoader.load();

                BillPreviewController previewController = previewLoader.getController();
                previewController.setBillText(reportText);

                Stage previewStage = new Stage();
                previewStage.setTitle("Sales Report (" + startDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")) + " to " + endDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")) + ")");
                previewStage.initModality(Modality.APPLICATION_MODAL);
                previewStage.setScene(new Scene(previewRoot));
                previewStage.showAndWait();
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Could not generate sales report: " + e.getMessage());
        }
    }

    private String generateSalesReport(LocalDate startDate, LocalDate endDate) {
        StringBuilder sb = new StringBuilder();
        sb.append(center("SALES REPORT", RECEIPT_WIDTH));
        sb.append(center("From " + startDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")), RECEIPT_WIDTH));
        sb.append(center("To " + endDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")), RECEIPT_WIDTH));
        sb.append(doubleLine);

        Map<LocalDate, Double> dailySales = salesService.getSalesByDateRange(startDate, endDate).stream()
                .collect(Collectors.groupingBy(
                        sale -> sale.getTimestamp().toLocalDate(),
                        Collectors.summingDouble(SaleRecord::getTotalAmount)));

        double grandTotal = 0;
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            double total = dailySales.getOrDefault(date, 0.0);
            sb.append(String.format("%-20s %10.2f\n", date.format(DateTimeFormatter.ofPattern("dd MMM yyyy")), total));
            grandTotal += total;
        }
        sb.append(line);
        sb.append(String.format("%-20s %10.2f\n", "GRAND TOTAL:", grandTotal));
        sb.append(doubleLine);
        return sb.toString();
    }

    @FXML
    private void handleExportToCsv() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Inventory as CSV");
        fileChooser.setInitialFileName("inventory_export.csv");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));

        File file = fileChooser.showSaveDialog(productTable.getScene().getWindow());

        if (file != null) {
            try (PrintWriter writer = new PrintWriter(file)) {
                // Write the CSV header
                writer.println("ID,Name,Price,Stock");

                // Write each product as a new line in the CSV
                for (Product product : inventoryService.getProducts()) {
                    writer.printf("%d,\"%s\",%.2f,%d\n",
                            product.getId(),
                            product.getName().replace("\"", "\"\""), // Escape double quotes
                            product.getPrice(),
                            product.getStock());
                }
                showAlert("Export Successful", "Inventory has been exported to " + file.getName());
            } catch (IOException e) {
                showAlert("Export Error", "Could not write to file: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }


    private void saveBillToFile(String fileName, String billText) {
        File receiptsDir = new File("receipts");
        if (!receiptsDir.exists()) {
            receiptsDir.mkdir(); // Create the receipts directory if it doesn't exist
        }

        
        try (PrintWriter out = new PrintWriter(fileName)) {
            out.println(billText);
            System.out.println("Bill saved to " + fileName);
        } catch (IOException e) {
            showAlert("Save Error", "Could not automatically save a copy of the bill to " + fileName);
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRemoveFromBill() {
        OrderItem selectedItem = billTable.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showAlert("No Selection", "Please select an item from the bill to remove.");
            return;
        }
        removeItemFromBill(selectedItem);
    }

    /**
     * Helper method to remove an item from the bill and restore its stock.
     * @param itemToRemove The OrderItem to be removed.
     */
    private void removeItemFromBill(OrderItem itemToRemove) {
        if (itemToRemove == null) return;


        // Add the stock back to the inventory
        Product product = itemToRemove.getProduct();
        int quantityToRemove = itemToRemove.getQuantity();
        product.setStock(product.getStock() + quantityToRemove);

        // Remove the item from the bill
        billList.remove(itemToRemove);
    }

    @FXML
    private void handleClearBill() {
        if (billList.isEmpty()) {
            showAlert("Empty Bill", "The bill is already empty.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Clear Bill");
        confirmation.setHeaderText("Are you sure you want to clear the entire bill?");
        confirmation.setContentText("This will remove all items and restore their stock counts.");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Restore stock for all items in the bill before clearing
            for (OrderItem item : billList) {
                item.getProduct().setStock(item.getProduct().getStock() + item.getQuantity());
            }
            billList.clear();
        }
    }

    /**
 * Handles the action of importing products from a CSV file.
 * It opens a FileChooser dialog for the user to select a CSV file.
 * The actual parsing and data processing logic should be implemented
 * where the TODO comment is.
 */
@FXML
private void handleImportProducts() {
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Open Product CSV File");
    fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("CSV Files", "*.csv"),
            new FileChooser.ExtensionFilter("All Files", "*.*")
    );

    // Get the stage from a component in the scene
    Stage stage = (Stage) productTable.getScene().getWindow();
    File selectedFile = fileChooser.showOpenDialog(stage);

    if (selectedFile != null) {
        System.out.println("Importing products from: " + selectedFile.getAbsolutePath());
        
        // TODO: Implement the logic to parse the CSV file and add/update products.
        // You can use a library like OpenCSV or Apache Commons CSV for robust CSV parsing.
        //
        // Example of what the logic might look like:
        //
        // try {
        //     List<Product> productsToImport = CsvParser.parse(selectedFile);
        //     productService.saveAll(productsToImport);
        //     showAlert(Alert.AlertType.INFORMATION, "Import Successful", "Products have been imported successfully.");
        //     refreshProductTable(); // Refresh the table to show new products
        // } catch (IOException e) {
        //     showAlert(Alert.AlertType.ERROR, "Import Failed", "Could not read the file: " + e.getMessage());
        // } catch (Exception e) {
        //     showAlert(Alert.AlertType.ERROR, "Import Failed", "An error occurred during import: " + e.getMessage());
        // }
    }
}


    @FXML
    private void handleDeleteProduct() {
        Product selectedProduct = productTable.getSelectionModel().getSelectedItem();
        if (selectedProduct == null) {
            showAlert("No Selection", "Please select a product from the inventory to delete.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Deletion");
        confirmation.setHeaderText("Delete Product: " + selectedProduct.getName());
        confirmation.setContentText("Are you sure you want to permanently delete this product? This action cannot be undone.");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            inventoryService.deleteProduct(selectedProduct);
        }
    }

private void updateDashboardStats() {
        if (inventoryService == null) return;

        ObservableList<Product> products = inventoryService.getProducts();
        int totalProducts = products.size();
        int totalStock = products.stream().mapToInt(Product::getStock).sum();
        double inventoryValue = products.stream().mapToDouble(p -> p.getPrice() * p.getStock()).sum();

        totalProductsLabel.setText(String.valueOf(totalProducts));
        totalStockLabel.setText(String.valueOf(totalStock));
        inventoryValueLabel.setText(String.format("\u20B9%.2f", inventoryValue));
    }

    private void updateSalesDashboard() {
        if (salesService == null) return;

        double todaySales = salesService.getTodaySalesTotal();
        todaySalesLabel.setText(String.format("\u20B9%.2f", todaySales));
    }

    private String center(String text, int width) {
        if (text.length() >= width) return text + "\n";
        int padding = (width - text.length()) / 2;
        return " ".repeat(padding) + text + "\n";
    }


    private void updateTotal() {
        double grossTotal = billList.stream()
                .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
                .sum();

        double totalItemDiscounts = billList.stream()
                .mapToDouble(OrderItem::getDiscount)
                .sum();

        double billDiscount = 0;
        try {
            if (totalDiscountField.getText() != null && !totalDiscountField.getText().isBlank()) {
                billDiscount = Double.parseDouble(totalDiscountField.getText());
            }
        } catch (NumberFormatException e) {
            // Ignore invalid input for now, treat as 0
        }

        double finalTotal = grossTotal - totalItemDiscounts - billDiscount;

        subtotalLabel.setText(String.format("\u20B9%.2f", grossTotal));
        discountLabel.setText(String.format("\u20B9%.2f", totalItemDiscounts + billDiscount));
        totalLabel.setText(String.format("\u20B9%.2f", finalTotal));
    }

    private String generateBillText(String billId, CustomerInfo customer) {
       
        StringBuilder sb = new StringBuilder();        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        
        
        sb.append(doubleLine);
        sb.append(center("Balaji Kirana General Stores", RECEIPT_WIDTH));
        sb.append(center("Your Trusted Local Grocer", RECEIPT_WIDTH));
        sb.append(doubleLine);
        sb.append("Date: ").append(dtf.format(LocalDateTime.now())).append("\n");
        sb.append("Bill ID: ").append(billId).append("\n");

        if (customer != null && !customer.name().isBlank()) {
            sb.append("Customer: ").append(customer.name()).append("\n");
        }
        if (customer != null && !customer.phone().isBlank()) {
            sb.append("Phone: ").append(customer.phone()).append("\n");
        }
        sb.append(line);
        sb.append(String.format("%-18s %3s %7s %5s %8s\n", "Item", "Qty", "Price", "Disc", "Total"));
        sb.append(line);

        // Add each item to the bill
        for (OrderItem item : billList) {
             // Truncate long item names to prevent breaking the format
            String itemName = item.getProduct().getName();
            if (itemName.length() > 17) {
                itemName = itemName.substring(0, 16) + ".";
            }
            sb.append(String.format("%-18s %3d %7.2f %5.2f %8.2f\n",
                    itemName,
                    item.getQuantity(),
                    item.getProduct().getPrice(),
                    item.getDiscount(),
                    item.getSubtotal()));
        }

        sb.append(line);
        double grossTotal = billList.stream().mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity()).sum();
        double totalItemDiscounts = billList.stream().mapToDouble(OrderItem::getDiscount).sum();
        double billDiscount = 0;
        try {
            if (totalDiscountField.getText() != null && !totalDiscountField.getText().isBlank()) {
                billDiscount = Double.parseDouble(totalDiscountField.getText());
            }
        } catch (NumberFormatException e) { /* ignore */ }
        double totalDiscount = totalItemDiscounts + billDiscount;
        double finalTotal = grossTotal - totalDiscount;

        sb.append(String.format("%34s %8.2f\n", "Subtotal: ", grossTotal));
        if (totalDiscount > 0) {
            sb.append(String.format("%34s %8.2f\n", "Total Discount: ", totalDiscount));
        }
        sb.append(String.format("%34s %8.2f\n", "FINAL TOTAL: ", finalTotal));
        sb.append(doubleLine); // This line was duplicated in previous diff, removing one.
        sb.append(center("Thank You For Your Business!", RECEIPT_WIDTH));
        sb.append(center("Please Visit Again!", RECEIPT_WIDTH));        
        sb.append(doubleLine);

        return sb.toString();
    }

   
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}