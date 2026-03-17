package com.balajikirana.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Represents a single, completed sales transaction.
 */
public class SaleRecord implements Serializable {
    private final double totalAmount;
    private final String timestamp; // Stored as ISO-8601 string for easy serialization

    public SaleRecord(double totalAmount, LocalDateTime timestamp) {
        this.totalAmount = totalAmount;
        this.timestamp = timestamp.toString();
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getTimestamp() {
        return LocalDateTime.parse(timestamp);
    }
}
