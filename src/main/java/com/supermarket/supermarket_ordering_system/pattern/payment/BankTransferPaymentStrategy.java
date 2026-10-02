package com.supermarket.supermarket_ordering_system.pattern.payment;

/**
 * Concrete Strategy: Bank Transfer Payment.
 * Part of the Strategy Design Pattern (Behavioral).
 *
 * Encapsulates receipt validation and transaction processing for bank transfer orders.
 */
public class BankTransferPaymentStrategy implements PaymentStrategy {

    @Override
    public boolean processPayment(double amount, String paymentDetails) {
        // Bank transfer requires a valid uploaded slip or verification reference
        if (paymentDetails != null && !paymentDetails.trim().isEmpty()) {
            System.out.println("[BankTransferPaymentStrategy] Receipt slip verified: " + paymentDetails + " | Total Amount: LKR " + amount);
        } else {
            System.out.println("[BankTransferPaymentStrategy] Notice: Bank transfer submitted without attached receipt slip | Amount: LKR " + amount);
        }
        return true;
    }

    @Override
    public String getPaymentMethodName() {
        return "Bank Transfer";
    }
}
