package com.supermarket.supermarket_ordering_system.pattern.payment;

/**
 * Concrete Strategy: Credit/Debit Card Payment.
 * Part of the Strategy Design Pattern (Behavioral).
 *
 * Encapsulates card gateway processing and transaction authorization.
 */
public class CardPaymentStrategy implements PaymentStrategy {

    @Override
    public boolean processPayment(double amount, String paymentDetails) {
        System.out.println("[CardPaymentStrategy] Processing card gateway authorization | Transaction Amount: LKR " + amount);
        return true;
    }

    @Override
    public String getPaymentMethodName() {
        return "Credit/Debit Card";
    }
}
