package com.balajikirana.service;

import com.balajikirana.model.SaleRecord;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SalesService {

    private static final String SALES_LOG_FILE = "sales_log.dat";
    private final ObservableList<SaleRecord> salesLog = FXCollections.observableArrayList();

    public SalesService() {
        loadSales();
    }

    public void recordSale(double totalAmount) {
        salesLog.add(new SaleRecord(totalAmount, LocalDateTime.now()));
    }

    public double getTodaySalesTotal() {
        LocalDate today = LocalDate.now();
        return salesLog.stream()
                .filter(sale -> sale.getTimestamp().toLocalDate().equals(today))
                .mapToDouble(SaleRecord::getTotalAmount)
                .sum();
    }

    public List<SaleRecord> getSalesByDateRange(LocalDate startDate, LocalDate endDate) {
        // Adjust end date to include the entire day
        LocalDate adjustedEndDate = endDate.plusDays(1);
        return salesLog.stream()
                .filter(sale -> !sale.getTimestamp().toLocalDate().isBefore(startDate) && sale.getTimestamp().toLocalDate().isBefore(adjustedEndDate))
                .toList();
    }


    private void loadSales() {
        File salesFile = new File(SALES_LOG_FILE);
        if (!salesFile.exists()) {
            System.out.println("Sales log file not found. Starting fresh.");
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(salesFile))) {
            @SuppressWarnings("unchecked")
            List<SaleRecord> loadedSales = (List<SaleRecord>) ois.readObject();
            if (loadedSales != null) {
                salesLog.setAll(loadedSales);
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Could not read sales log file. It might be corrupt. Error: " + e.getMessage());
        }
    }

    public void saveSales() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SALES_LOG_FILE))) {
            oos.writeObject(new ArrayList<>(salesLog));
            System.out.println("Sales log successfully saved to " + SALES_LOG_FILE);
        } catch (IOException e) {
            System.err.println("Error saving sales log to file.");
            e.printStackTrace();
        }
    }
}
