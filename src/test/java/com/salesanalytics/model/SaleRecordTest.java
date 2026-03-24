package com.salesanalytics.model;

import org.junit.jupiter.api.*;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link SaleRecord}.
 *
 * Verifies that the compact constructor correctly validates all fields
 * and that valid records are created without error.
 */
class SaleRecordTest {

    @Test
    void validRecordCreation() {
        SaleRecord record = new SaleRecord(
                "TXN-001", LocalDate.of(2024, 1, 1),
                "North", "Alice Johnson", "Electronics",
                5, 100.0, 500.0
        );
        assertEquals("TXN-001", record.transactionId());
        assertEquals("North", record.region());
        assertEquals(500.0, record.totalAmount());
    }

    @Test
    void rejectBlankTransactionId() {
        assertThrows(IllegalArgumentException.class, () ->
                new SaleRecord("", LocalDate.of(2024, 1, 1), "North", "Alice",
                        "Electronics", 1, 100.0, 100.0));
    }

    @Test
    void rejectNullDate() {
        assertThrows(IllegalArgumentException.class, () ->
                new SaleRecord("T1", null, "North", "Alice",
                        "Electronics", 1, 100.0, 100.0));
    }

    @Test
    void rejectNegativeQuantity() {
        assertThrows(IllegalArgumentException.class, () ->
                new SaleRecord("T1", LocalDate.of(2024, 1, 1), "North", "Alice",
                        "Electronics", -1, 100.0, 100.0));
    }

    @Test
    void rejectNegativeUnitPrice() {
        assertThrows(IllegalArgumentException.class, () ->
                new SaleRecord("T1", LocalDate.of(2024, 1, 1), "North", "Alice",
                        "Electronics", 1, -50.0, 100.0));
    }

    @Test
    void rejectNegativeTotalAmount() {
        assertThrows(IllegalArgumentException.class, () ->
                new SaleRecord("T1", LocalDate.of(2024, 1, 1), "North", "Alice",
                        "Electronics", 1, 100.0, -100.0));
    }

    @Test
    void zeroQuantityIsValid() {
        SaleRecord record = new SaleRecord(
                "T1", LocalDate.of(2024, 1, 1), "North", "Alice",
                "Electronics", 0, 100.0, 0.0
        );
        assertEquals(0, record.quantity());
    }

    @Test
    void nullTransactionIdThrows() {
        assertThrows(IllegalArgumentException.class, () ->
                new SaleRecord(null, LocalDate.of(2024, 1, 1), "North", "Alice",
                        "Electronics", 1, 100.0, 100.0));
    }

    @Test
    void nullRegionThrows() {
        assertThrows(IllegalArgumentException.class, () ->
                new SaleRecord("T1", LocalDate.of(2024, 1, 1), null, "Alice",
                        "Electronics", 1, 100.0, 100.0));
    }

    @Test
    void nullSalespersonThrows() {
        assertThrows(IllegalArgumentException.class, () ->
                new SaleRecord("T1", LocalDate.of(2024, 1, 1), "North", null,
                        "Electronics", 1, 100.0, 100.0));
    }

    @Test
    void nullCategoryThrows() {
        assertThrows(IllegalArgumentException.class, () ->
                new SaleRecord("T1", LocalDate.of(2024, 1, 1), "North", "Alice",
                        null, 1, 100.0, 100.0));
    }

    @Test
    void zeroPriceAndTotalIsValid() {
        SaleRecord record = new SaleRecord("T1", LocalDate.of(2024, 1, 1), "North", "Alice",
                "Electronics", 0, 0.0, 0.0);
        assertEquals(0.0, record.unitPrice());
        assertEquals(0.0, record.totalAmount());
    }

    @Test
    void largeValues() {
        SaleRecord record = new SaleRecord(
                "T_LARGE", LocalDate.of(2024, 12, 31), "Global", "Top Performer", "Premium",
                1_000_000, 999_999.99, 999_999_990.0
        );
        assertEquals(1_000_000, record.quantity());
        assertEquals(999_999.99, record.unitPrice());
    }

    @Test
    void equalityBasedOnValues() {
        SaleRecord r1 = new SaleRecord("T1", LocalDate.of(2024, 1, 1), "North", "Alice",
                "Electronics", 1, 100.0, 100.0);
        SaleRecord r2 = new SaleRecord("T1", LocalDate.of(2024, 1, 1), "North", "Alice",
                "Electronics", 1, 100.0, 100.0);
        assertEquals(r1, r2);
    }

    @Test
    void inequalityOnDifferentTransactionId() {
        SaleRecord r1 = new SaleRecord("T1", LocalDate.of(2024, 1, 1), "North", "Alice",
                "Electronics", 1, 100.0, 100.0);
        SaleRecord r2 = new SaleRecord("T2", LocalDate.of(2024, 1, 1), "North", "Alice",
                "Electronics", 1, 100.0, 100.0);
        assertNotEquals(r1, r2);
    }

    @Test
    void blankRegionThrows() {
        assertThrows(IllegalArgumentException.class, () ->
                new SaleRecord("T1", LocalDate.of(2024, 1, 1), "", "Alice",
                        "Electronics", 1, 100.0, 100.0));
    }

    @Test
    void blankSalespersonThrows() {
        assertThrows(IllegalArgumentException.class, () ->
                new SaleRecord("T1", LocalDate.of(2024, 1, 1), "North", "   ",
                        "Electronics", 1, 100.0, 100.0));
    }

    @Test
    void blankCategoryThrows() {
        assertThrows(IllegalArgumentException.class, () ->
                new SaleRecord("T1", LocalDate.of(2024, 1, 1), "North", "Alice",
                        "\t", 1, 100.0, 100.0));
    }
}
