package com.salesanalytics.loader;

import com.salesanalytics.exception.DataLoadException;
import com.salesanalytics.logger.AppLogger;
import com.salesanalytics.model.SaleRecord;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads {@link SaleRecord} objects from CSV files.
 *
 * <h2>Supported CSV Formats</h2>
 * <ul>
 *   <li><b>7-column</b>: {@code transactionId, date, region, salesperson,
 *       productCategory, quantity, unitPrice}  — {@code totalAmount} is
 *       computed automatically as {@code quantity × unitPrice}.</li>
 *   <li><b>8-column</b>: {@code transactionId, date, region, salesperson,
 *       productCategory, quantity, unitPrice, totalAmount}  — the explicit
 *       value is used as-is.</li>
 * </ul>
 *
 * <h2>Error Handling</h2>
 * <p>Malformed rows are <em>skipped with a warning</em>; the rest of the file
 * continues to load. The entire load only fails ({@link DataLoadException})
 * when the source cannot be opened at all.</p>
 *
 * <p>This is a utility class and cannot be instantiated.</p>
 */
public final class CsvSalesLoader {

    // Prevent instantiation
    private CsvSalesLoader() { }

    // ── Public Entry Points ─────────────────────────────────────────────────

    /**
     * Loads records from a CSV file on the filesystem.
     *
     * @param filePath absolute or relative path to the CSV file
     * @return an immutable list of valid {@link SaleRecord} objects
     * @throws IllegalArgumentException if {@code filePath} is null or blank
     * @throws DataLoadException        if the file cannot be opened or read
     */
    public static List<SaleRecord> loadFromFile(String filePath) throws DataLoadException {
        if (filePath == null || filePath.isBlank())
            throw new IllegalArgumentException("filePath must not be null or blank");

        try (BufferedReader reader =
                     Files.newBufferedReader(Path.of(filePath), StandardCharsets.UTF_8)) {
            return parseRows(reader, filePath);
        } catch (IOException ex) {
            throw new DataLoadException("Cannot read CSV file: " + filePath, ex);
        }
    }

    /**
     * Loads records from a classpath resource (e.g. {@code "/sales_data.csv"}).
     *
     * @param resourcePath classpath-relative path including leading slash
     * @return an immutable list of valid {@link SaleRecord} objects
     * @throws DataLoadException if the resource is not found or cannot be read
     */
    public static List<SaleRecord> loadFromClasspath(String resourcePath) throws DataLoadException {
        InputStream inputStream = CsvSalesLoader.class.getResourceAsStream(resourcePath);
        if (inputStream == null)
            throw new DataLoadException("Classpath resource not found: " + resourcePath);

        try (BufferedReader reader =
                     new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            return parseRows(reader, resourcePath);
        } catch (IOException ex) {
            throw new DataLoadException("Error reading classpath resource: " + resourcePath, ex);
        }
    }

    // ── Internal Parsing ────────────────────────────────────────────────────

    /**
     * Reads all rows from the given {@link BufferedReader}, skipping the
     * header line and any blank lines.  Malformed data rows are skipped with
     * a warning rather than aborting the load.
     */
    private static List<SaleRecord> parseRows(BufferedReader reader, String source)
            throws IOException {

        List<SaleRecord> records = new ArrayList<>();
        String line;
        int lineNumber = 0;
        int skippedCount = 0;

        while ((line = reader.readLine()) != null) {
            lineNumber++;

            // Always skip the first (header) line
            if (lineNumber == 1) continue;

            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue; // skip blank lines

            try {
                records.add(parseSingleRow(trimmed, lineNumber));
            } catch (Exception ex) {
                skippedCount++;
                AppLogger.warn(source + " | Line " + lineNumber
                        + " skipped — " + ex.getMessage());
            }
        }

        AppLogger.logLoadSummary(source, records.size(), skippedCount);
        return List.copyOf(records); // return immutable snapshot
    }

    /**
     * Parses a single CSV row into a {@link SaleRecord}.
     *
     * <p>Accepts exactly 7 columns (totalAmount computed) or 8 columns
     * (totalAmount explicit). Any other column count throws.</p>
     */
    private static SaleRecord parseSingleRow(String row, int lineNumber) {
        String[] columns = row.split(",", -1);

        if (columns.length < 7 || columns.length > 8) {
            throw new IllegalArgumentException(
                    "Expected 7 or 8 columns but found " + columns.length);
        }

        String transactionId  = columns[0].trim();
        LocalDate date        = toLocalDate(columns[1].trim(), lineNumber);
        String region         = columns[2].trim();
        String salesperson    = columns[3].trim();
        String productCategory = columns[4].trim();
        int    quantity       = toInt(columns[5].trim(), "quantity", lineNumber);
        double unitPrice      = toDouble(columns[6].trim(), "unitPrice", lineNumber);

        double totalAmount;
        if (columns.length == 8 && !columns[7].trim().isEmpty()) {
            totalAmount = toDouble(columns[7].trim(), "totalAmount", lineNumber);
        } else {
            // Derive from quantity × unitPrice when column is absent or empty
            totalAmount = (double) quantity * unitPrice;
        }

        return new SaleRecord(
                transactionId, date, region, salesperson,
                productCategory, quantity, unitPrice, totalAmount);
    }

    // ── Type-Conversion Helpers ─────────────────────────────────────────────

    private static LocalDate toLocalDate(String value, int lineNumber) {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "Line " + lineNumber + ": invalid date value '" + value + "'");
        }
    }

    private static int toInt(String value, String fieldName, int lineNumber) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Line " + lineNumber + ": invalid integer for '"
                            + fieldName + "' — got '" + value + "'");
        }
    }

    private static double toDouble(String value, String fieldName, int lineNumber) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Line " + lineNumber + ": invalid decimal for '"
                            + fieldName + "' — got '" + value + "'");
        }
    }
}
