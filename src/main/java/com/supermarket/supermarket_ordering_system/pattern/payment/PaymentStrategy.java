package com.supermarket.supermarket_ordering_system.pattern.payment;

/**
 * Strategy Pattern: Payment Strategy Interface.
 * Gang of Four (GoF) Category: Behavioral Design Pattern.
 *
 * Defines the common abstraction for all payment execution algorithms.
 * Encapsulates interchangeable payment methods so that algorithms can vary independently
 * from the client (ShoppingCartController) that uses them.
 */
public interface PaymentStrategy {

    /**
     * Executes payment processing logic for the given amount and reference details.
     *
     * @param amount         total order monetary amount
     * @param paymentDetails reference details (e.g., bank receipt filename, card token)
     * @return true if payment processing/verification succeeds
     */
    boolean processPayment(double amount, String paymentDetails);

    /**
     * Returns the human-readable name of the payment method.
     *
     * @return payment method name
     */
    String getPaymentMethodName();
}
