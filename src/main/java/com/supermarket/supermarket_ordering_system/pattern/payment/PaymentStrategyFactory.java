package com.supermarket.supermarket_ordering_system.pattern.payment;

import org.springframework.stereotype.Component;

/**
 * Factory Pattern: Factory for PaymentStrategy object instantiation.
 * Gang of Four (GoF) Category: Creational Design Pattern.
 *
 * Centralizes the decision logic for creating appropriate concrete PaymentStrategy instances.
 * Adheres to:
 * - Single Responsibility Principle (SRP): Isolates object instantiation from controller logic.
 * - Open/Closed Principle (OCP): New payment algorithms can be plugged in without modifying existing client code.
 */
@Component
public class PaymentStrategyFactory {

    /**
     * Factory Method to instantiate the appropriate PaymentStrategy.
     *
     * @param paymentMethod name or code of the chosen payment method
     * @return concrete instance implementing PaymentStrategy
     */
    public PaymentStrategy getPaymentStrategy(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            return new BankTransferPaymentStrategy(); // Default fallback
        }

        String normalized = paymentMethod.trim().toLowerCase();

        if (normalized.contains("pickup") || normalized.contains("store") || normalized.contains("counter")) {
            return new StorePickupPaymentStrategy();
        } else if (normalized.contains("cash") || normalized.contains("cod") || normalized.contains("delivery")) {
            return new CashOnDeliveryPaymentStrategy();
        } else if (normalized.contains("card") || normalized.contains("credit") || normalized.contains("debit")) {
            return new CardPaymentStrategy();
        } else {
            // Default to Bank Transfer
            return new BankTransferPaymentStrategy();
        }
    }
}
