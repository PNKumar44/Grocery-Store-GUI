package com.balajikirana.model;

/**
 * A simple record to hold customer details for a bill.
 * @param name The customer's name. Can be empty.
 * @param phone The customer's phone number. Can be empty.
 */
public record CustomerInfo(String name, String phone) {}

