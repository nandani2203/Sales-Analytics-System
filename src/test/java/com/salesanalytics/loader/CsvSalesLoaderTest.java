package com.salesanalytics.loader;

import com.salesanalytics.model.SaleRecord;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link CsvSalesLoader}.
 *
 * Each test writes a small CSV to a temporary directory and verifies that
 * records are parsed, computed, or skipped as expected.
 */
class CsvSalesLoaderTest {

    @TempDir
    Path tempDir;

    // ── Happy-path loading ───────────────────────────────────────────────────

    @Test
    void loadValidEightColumnCsv() throws IOException {
        String csv = "transactionId,date,region,salesperson,productCategory,quantity,unitPrice,totalAmount\n"
                + "T1,2024-01-01,North,Alice,Electronics,1,100.0,100.0\n";
        Path file = tempDir.resolve("valid.csv");
        Files.writeString(file, csv);

        List<SaleRecord> records = CsvSalesLoader.loadFromFile(file.toString());
        assertEquals(1, records.size());
        assertEquals("T1", records.get(0).transactionId());
        assertEquals(LocalDate.of(2024, 1, 1), records.get(0).date());
    }

    @Test
    void computesTotalAmountWhenSevenColumns() throws IOException {
        String csv = "transactionId,date,region,salesperson,productCategory,quantity,unitPrice\n"
                + "T1,2024-01-01,North,Alice,Electronics,2,50.0\n";
        Path file = tempDir.resolve("seven-col.csv");
        Files.writeString(file, csv);

        List<SaleRecord> records = CsvSalesLoader.loadFromFile(file.toString());
        assertEquals(1, records.size());
        assertEquals(100.0, records.get(0).totalAmount()); // 2 × 50.0
    }

    @Test
    void loadMultipleValidRecords() throws IOException {
        String csv = "transactionId,date,region,salesperson,productCategory,quantity,unitPrice,totalAmount\n"
                + "T1,2024-01-01,North,Alice,Electronics,1,100.0,100.0\n"
                + "T2,2024-01-02,South,Bob,Clothing,2,50.0,100.0\n"
                + "T3,2024-01-03,West,Carol,Furniture,3,75.0,225.0\n";
        Path file = tempDir.resolve("multi.csv");
        Files.writeString(file, csv);

        List<SaleRecord> records = CsvSalesLoader.loadFromFile(file.toString());
        assertEquals(3, records.size());
        assertEquals("South", records.get(1).region());
    }

    @Test
    void emptyFileReturnsEmptyList() throws IOException {
        String csv = "transactionId,date,region,salesperson,productCategory,quantity,unitPrice,totalAmount\n";
        Path file = tempDir.resolve("empty.csv");
        Files.writeString(file, csv);

        assertEquals(0, CsvSalesLoader.loadFromFile(file.toString()).size());
    }

    // ── Error / skip behaviour ───────────────────────────────────────────────

    @Test
    void malformedRowIsSkippedAndRestLoads() throws IOException {
        String csv = "transactionId,date,region,salesperson,productCategory,quantity,unitPrice\n"
                + "bad,row,here\n"
                + "T2,2024-02-02,South,Bob,Clothing,2,50.0\n";
        Path file = tempDir.resolve("bad-row.csv");
        Files.writeString(file, csv);

        List<SaleRecord> records = CsvSalesLoader.loadFromFile(file.toString());
        assertEquals(1, records.size());
        assertEquals("T2", records.get(0).transactionId());
    }

    @Test
    void invalidDateFormatCausesRowSkip() throws IOException {
        String csv = "transactionId,date,region,salesperson,productCategory,quantity,unitPrice,totalAmount\n"
                + "T1,not-a-date,North,Alice,Electronics,1,100.0,100.0\n"
                + "T2,2024-01-02,North,Bob,Clothing,2,50.0,100.0\n";
        Path file = tempDir.resolve("bad-date.csv");
        Files.writeString(file, csv);

        List<SaleRecord> records = CsvSalesLoader.loadFromFile(file.toString());
        assertEquals(1, records.size());
        assertEquals("T2", records.get(0).transactionId());
    }

    @Test
    void invalidNumberFormatCausesRowSkip() throws IOException {
        String csv = "transactionId,date,region,salesperson,productCategory,quantity,unitPrice,totalAmount\n"
                + "T1,2024-01-01,North,Alice,Electronics,abc,100.0,100.0\n"
                + "T2,2024-01-02,North,Bob,Clothing,2,50.0,100.0\n";
        Path file = tempDir.resolve("bad-num.csv");
        Files.writeString(file, csv);

        List<SaleRecord> records = CsvSalesLoader.loadFromFile(file.toString());
        assertEquals(1, records.size());
        assertEquals("T2", records.get(0).transactionId());
    }

    @Test
    void negativeQuantityCausesRowSkip() throws IOException {
        String csv = "transactionId,date,region,salesperson,productCategory,quantity,unitPrice,totalAmount\n"
                + "T1,2024-01-01,North,Alice,Electronics,-1,100.0,-100.0\n"
                + "T2,2024-01-02,South,Bob,Clothing,1,50.0,50.0\n";
        Path file = tempDir.resolve("neg-qty.csv");
        Files.writeString(file, csv);

        List<SaleRecord> records = CsvSalesLoader.loadFromFile(file.toString());
        assertEquals(1, records.size());
        assertEquals("T2", records.get(0).transactionId());
    }

    @Test
    void tooFewColumnsAreSkipped() throws IOException {
        String csv = "transactionId,date,region,salesperson,productCategory\n"
                + "T1,2024-01-01,North,Alice,Electronics\n";
        Path file = tempDir.resolve("few-cols.csv");
        Files.writeString(file, csv);

        assertEquals(0, CsvSalesLoader.loadFromFile(file.toString()).size());
    }

    @Test
    void tooManyColumnsAreSkipped() throws IOException {
        String csv = "transactionId,date,region,salesperson,productCategory,quantity,unitPrice,totalAmount,extra\n"
                + "T1,2024-01-01,North,Alice,Electronics,1,100.0,100.0,ignored\n";
        Path file = tempDir.resolve("extra-cols.csv");
        Files.writeString(file, csv);

        assertEquals(0, CsvSalesLoader.loadFromFile(file.toString()).size());
    }

    @Test
    void blankLinesAreSkipped() throws IOException {
        String csv = "transactionId,date,region,salesperson,productCategory,quantity,unitPrice,totalAmount\n"
                + "T1,2024-01-01,North,Alice,Electronics,1,100.0,100.0\n"
                + "\n"
                + "T2,2024-01-02,South,Bob,Clothing,2,50.0,100.0\n";
        Path file = tempDir.resolve("blanks.csv");
        Files.writeString(file, csv);

        assertEquals(2, CsvSalesLoader.loadFromFile(file.toString()).size());
    }

    // ── Edge values ──────────────────────────────────────────────────────────

    @Test
    void zeroQuantityAndPriceAreAccepted() throws IOException {
        String csv = "transactionId,date,region,salesperson,productCategory,quantity,unitPrice,totalAmount\n"
                + "T1,2024-01-01,North,Alice,Electronics,0,0.0,0.0\n";
        Path file = tempDir.resolve("zeros.csv");
        Files.writeString(file, csv);

        List<SaleRecord> records = CsvSalesLoader.loadFromFile(file.toString());
        assertEquals(1, records.size());
        assertEquals(0, records.get(0).quantity());
        assertEquals(0.0, records.get(0).unitPrice());
    }

    @Test
    void largeNumericValuesAreAccepted() throws IOException {
        String csv = "transactionId,date,region,salesperson,productCategory,quantity,unitPrice,totalAmount\n"
                + "T1,2024-01-01,North,Alice,Electronics,1000,999999.99,999999990.0\n";
        Path file = tempDir.resolve("large.csv");
        Files.writeString(file, csv);

        List<SaleRecord> records = CsvSalesLoader.loadFromFile(file.toString());
        assertEquals(1, records.size());
        assertEquals(1000, records.get(0).quantity());
    }

    @Test
    void totalAmountWithSurroundingWhitespaceIsParsed() throws IOException {
        String csv = "transactionId,date,region,salesperson,productCategory,quantity,unitPrice,totalAmount\n"
                + "T1,2024-01-01,North,Alice,Electronics,1,100.0, 100.0 \n";
        Path file = tempDir.resolve("spaces.csv");
        Files.writeString(file, csv);

        List<SaleRecord> records = CsvSalesLoader.loadFromFile(file.toString());
        assertEquals(1, records.size());
        assertEquals(100.0, records.get(0).totalAmount());
    }

    // ── Exception handling ───────────────────────────────────────────────────

    @Test
    void fileNotFoundThrowsDataLoadException() {
        assertThrows(IOException.class, () ->
                CsvSalesLoader.loadFromFile("/nonexistent/path/missing.csv"));
    }

    @Test
    void classpathResourceNotFoundThrowsDataLoadException() {
        assertThrows(IOException.class, () ->
                CsvSalesLoader.loadFromClasspath("/no-such-resource.csv"));
    }

    @Test
    void nullFilePathThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () ->
                CsvSalesLoader.loadFromFile(null));
    }

    @Test
    void blankFilePathThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () ->
                CsvSalesLoader.loadFromFile("   "));
    }
}
