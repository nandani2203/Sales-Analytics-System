package com.salesanalytics.model;

import java.time.LocalDate;

/**
 * Immutable record representing a single sales transaction.
 *
 * <p>All fields are validated at construction time — no invalid
 * {@code SaleRecord} can ever be created.</p>
 *
 * Fields:
 * <ul>
 *   <li>{@code transactionId}   – unique identifier for the transaction</li>
 *   <li>{@code date}            – calendar date the sale was made</li>
 *   <li>{@code region}          – geographic region (e.g. "North", "South")</li>
 *   <li>{@code salesperson}     – name of the salesperson who closed the deal</li>
 *   <li>{@code productCategory} – product line / category (e.g. "Electronics")</li>
 *   <li>{@code quantity}        – number of units sold (must be ≥ 0)</li>
 *   <li>{@code unitPrice}       – price per unit in USD (must be ≥ 0)</li>
 *   <li>{@code totalAmount}     – total value of the transaction (must be ≥ 0)</li>
 * </ul>
 */
public record SaleRecord(
        String transactionId,
        LocalDate date,
        String region,
        String salesperson,
        String productCategory,
        int quantity,
        double unitPrice,
        double totalAmount
) {
    /**
     * Compact canonical constructor — validates every field before the
     * record object is created.
     */
    public SaleRecord {
        if (transactionId == null || transactionId.isBlank())
            throw new IllegalArgumentException("transactionId must not be blank");
        if (date == null)
            throw new IllegalArgumentException("date must not be null");
        if (region == null || region.isBlank())
            throw new IllegalArgumentException("region must not be blank");
        if (salesperson == null || salesperson.isBlank())
            throw new IllegalArgumentException("salesperson must not be blank");
        if (productCategory == null || productCategory.isBlank())
            throw new IllegalArgumentException("productCategory must not be blank");
        if (quantity < 0)
            throw new IllegalArgumentException("quantity must be >= 0, got " + quantity);
        if (unitPrice < 0)
            throw new IllegalArgumentException("unitPrice must be >= 0, got " + unitPrice);
        if (totalAmount < 0)
            throw new IllegalArgumentException("totalAmount must be >= 0, got " + totalAmount);
    }
}
