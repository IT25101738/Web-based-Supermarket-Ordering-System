package com.supermarket.supermarket_ordering_system.pattern.payment;

/**
 * Concrete Strategy: Cash On Delivery (COD).
 * Part of the Strategy Design Pattern (Behavioral).
 *
 * Encapsulates payment confirmation for cash collected upon physical grocery delivery.
 */
public class CashOnDeliveryPaymentStrategy implements PaymentStrategy {

    @Override
    public boolean processPayment(double amount, String paymentDetails) {
        System.out.println("[CashOnDeliveryPaymentStrategy] Order scheduled for Cash On Delivery | Amount Due Upon Handover: LKR " + amount);
        return true;
    }

    @Override
    public String getPaymentMethodName() {
        return "Cash on Delivery";
    }
}
