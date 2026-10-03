package com.supermarket.supermarket_ordering_system.pattern.payment;

/**
 * Concrete Strategy: Store Pickup Payment.
 * Part of the Strategy Design Pattern (Behavioral).
 *
 * Encapsulates order verification for store counter settlement (Cash or Card on pickup).
 */
public class StorePickupPaymentStrategy implements PaymentStrategy {

    @Override
    public boolean processPayment(double amount, String paymentDetails) {
        System.out.println("[StorePickupPaymentStrategy] Order scheduled for Store Pickup | Payment due at counter upon collection: LKR " + amount);
        return true;
    }

    @Override
    public String getPaymentMethodName() {
        return "Pay at Store Counter";
    }
}
