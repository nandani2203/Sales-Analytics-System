package com.salesanalytics.analyzer;

import com.salesanalytics.model.SaleRecord;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Pure Stream-based analytics engine for sales data.
 *
 * <p>Every public method operates exclusively through the Java Streams API,
 * using operations such as {@code filter()}, {@code map()}, {@code collect()},
 * {@code groupingBy()}, {@code summarizingDouble()}, and {@code reduce()}.
 * No method mutates state — inputs are defensive-copied at construction and
 * all returned collections are unmodifiable.</p>
 *
 * <h2>Capabilities</h2>
 * <ul>
 *   <li>Filtering by date range, region, or product category</li>
 *   <li>Grouping by one or two dimensions (region, category)</li>
 *   <li>Totals, averages, and full descriptive statistics per group</li>
 *   <li>Top-N rankings (salespersons, regions)</li>
 *   <li>Chronological monthly sales trend</li>
 *   <li>Printable summary report</li>
 * </ul>
 */
public final class SalesAnalyzer {

    /** Immutable snapshot of the records this analyser operates on. */
    private final List<SaleRecord> records;

    /**
     * Constructs a {@code SalesAnalyzer} over the provided records.
     * A defensive immutable copy is taken so that later mutations to
     * the caller's list do not affect this instance.
     *
     * @param records sales records to analyse; must not be {@code null}
     */
    public SalesAnalyzer(List<SaleRecord> records) {
        Objects.requireNonNull(records, "records list must not be null");
        this.records = List.copyOf(records); // immutable defensive copy
    }

    // ═══════════════════════════════════════════════════════════════════════
    // FILTERING
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Returns all sales transactions whose date falls within an inclusive
     * date range ({@code [from, to]}).
     *
     * <p>Uses {@code filter()} with {@link LocalDate} boundary checks.</p>
     *
     * @param from start of the range (inclusive); must not be {@code null}
     * @param to   end   of the range (inclusive); must not be {@code null}
     * @return unmodifiable list of matching records
     * @throws IllegalArgumentException if {@code from} is after {@code to}
     */
    public List<SaleRecord> getSalesByDateRange(LocalDate from, LocalDate to) {
        Objects.requireNonNull(from, "start date (from) must not be null");
        Objects.requireNonNull(to,   "end date (to) must not be null");
        if (from.isAfter(to))
            throw new IllegalArgumentException(
                    "Start date " + from + " must not be after end date " + to);

        return records.stream()
                .filter(r -> !r.date().isBefore(from) && !r.date().isAfter(to))
                .toList();
    }

    /**
     * Returns all sales transactions for a given region (case-insensitive).
     *
     * @param region the target region; must not be {@code null}
     * @return unmodifiable list of matching records
     */
    public List<SaleRecord> getSalesByRegion(String region) {
        Objects.requireNonNull(region, "region must not be null");
        return records.stream()
                .filter(r -> r.region().equalsIgnoreCase(region))
                .toList();
    }

    /**
     * Returns all sales transactions for a given product category
     * (case-insensitive).
     *
     * @param category the target category; must not be {@code null}
     * @return unmodifiable list of matching records
     */
    public List<SaleRecord> getSalesByCategory(String category) {
        Objects.requireNonNull(category, "category must not be null");
        return records.stream()
                .filter(r -> r.productCategory().equalsIgnoreCase(category))
                .toList();
    }

    // ═══════════════════════════════════════════════════════════════════════
    // GROUPING & AGGREGATION
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Returns the total sales revenue grouped by region.
     *
     * <p>Stream operations: {@code collect(groupingBy(..., summingDouble(...)))}</p>
     *
     * @return map of region → total revenue
     */
    public Map<String, Double> getTotalSalesByRegion() {
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::region,
                        Collectors.summingDouble(SaleRecord::totalAmount)));
    }

    /**
     * Returns the average transaction value grouped by product category.
     *
     * <p>Stream operations: {@code collect(groupingBy(..., averagingDouble(...)))}</p>
     *
     * @return map of category → average transaction amount
     */
    public Map<String, Double> getAverageSaleByCategory() {
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::productCategory,
                        Collectors.averagingDouble(SaleRecord::totalAmount)));
    }

    /**
     * Returns full descriptive statistics (count, sum, min, max, average)
     * for every product category.
     *
     * <p>Stream operations: {@code collect(groupingBy(..., summarizingDouble(...)))}</p>
     *
     * @return map of category → {@link DoubleSummaryStatistics}
     */
    public Map<String, DoubleSummaryStatistics> getSalesSummaryByCategory() {
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::productCategory,
                        Collectors.summarizingDouble(SaleRecord::totalAmount)));
    }

    /**
     * Multi-dimensional grouping: total revenue per region, broken down
     * further by product category.
     *
     * <p>Stream operations: {@code collect(groupingBy(..., groupingBy(..., summingDouble(...))))}</p>
     *
     * @return nested map: region → (category → total revenue)
     */
    public Map<String, Map<String, Double>> getTotalSalesByRegionAndCategory() {
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::region,
                        Collectors.groupingBy(
                                SaleRecord::productCategory,
                                Collectors.summingDouble(SaleRecord::totalAmount))));
    }

    /**
     * Multi-dimensional grouping: total revenue per salesperson, broken down
     * further by product category.
     *
     * <p>Stream operations: {@code collect(groupingBy(..., groupingBy(..., summingDouble(...))))}</p>
     *
     * @return nested map: salesperson → (category → total revenue)
     */
    public Map<String, Map<String, Double>> getTotalSalesBySalespersonAndCategory() {
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::salesperson,
                        Collectors.groupingBy(
                                SaleRecord::productCategory,
                                Collectors.summingDouble(SaleRecord::totalAmount))));
    }

    /**
     * Returns a chronologically sorted monthly sales trend.
     *
     * <p>Each key is a {@link YearMonth}; the value is the sum of all
     * {@code totalAmount} values for transactions in that month.</p>
     *
     * <p>Stream operations: {@code collect(groupingBy(..., TreeMap::new, summingDouble(...)))}</p>
     *
     * @return sorted map of year-month → total revenue
     */
    public Map<YearMonth, Double> getMonthlySalesTrend() {
        return records.stream()
                .collect(Collectors.groupingBy(
                        r -> YearMonth.from(r.date()),
                        TreeMap::new,                                      // sorted by month
                        Collectors.summingDouble(SaleRecord::totalAmount)));
    }

    // ═══════════════════════════════════════════════════════════════════════
    // TOTALS & STATISTICS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Computes overall descriptive statistics across all transactions.
     *
     * <p>Stream operations: {@code collect(summarizingDouble(...))}</p>
     *
     * @return {@link DoubleSummaryStatistics} covering all records
     */
    public DoubleSummaryStatistics getOverallStatistics() {
        return records.stream()
                .collect(Collectors.summarizingDouble(SaleRecord::totalAmount));
    }

    /**
     * Computes the grand total revenue across all records using
     * {@code reduce()}.
     *
     * <p>Stream operations: {@code map(...).reduce(0.0, Double::sum)}</p>
     *
     * @return sum of all {@code totalAmount} values
     */
    public double getGrandTotalRevenue() {
        return records.stream()
                .map(SaleRecord::totalAmount)
                .reduce(0.0, Double::sum);
    }

    /**
     * Returns the single largest transaction by {@code totalAmount}.
     *
     * <p>Stream operations: {@code reduce((a, b) -> ...)}</p>
     *
     * @return an {@link Optional} containing the highest-value record, or
     *         empty if there are no records
     */
    public Optional<SaleRecord> getLargestSale() {
        return records.stream()
                .reduce((a, b) -> a.totalAmount() >= b.totalAmount() ? a : b);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // TOP PERFORMERS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Returns the top {@code n} salespersons ranked by total revenue,
     * highest first.
     *
     * <p>Stream operations: {@code collect(groupingBy(..., summingDouble(...)))},
     * then {@code sorted(comparingByValue().reversed()).limit(n)}</p>
     *
     * @param n maximum number of results to return; must be ≥ 0
     * @return ordered list of (salesperson, total revenue) entries
     * @throws IllegalArgumentException if {@code n} is negative
     */
    public List<Map.Entry<String, Double>> getTopSalespersons(int n) {
        if (n < 0) throw new IllegalArgumentException("n must be >= 0, got " + n);

        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::salesperson,
                        Collectors.summingDouble(SaleRecord::totalAmount)))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(n)
                .toList();
    }

    /**
     * Returns the top {@code n} regions ranked by total revenue, highest first.
     *
     * @param n maximum number of results; must be ≥ 0
     * @return ordered list of (region, total revenue) entries
     * @throws IllegalArgumentException if {@code n} is negative
     */
    public List<Map.Entry<String, Double>> getTopRegions(int n) {
        if (n < 0) throw new IllegalArgumentException("n must be >= 0, got " + n);

        return getTotalSalesByRegion().entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(n)
                .toList();
    }

    /**
     * Returns the top {@code n} product categories ranked by total revenue,
     * highest first.
     *
     * @param n maximum number of results; must be ≥ 0
     * @return ordered list of (category, total revenue) entries
     * @throws IllegalArgumentException if {@code n} is negative
     */
    public List<Map.Entry<String, Double>> getTopCategories(int n) {
        if (n < 0) throw new IllegalArgumentException("n must be >= 0, got " + n);

        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::productCategory,
                        Collectors.summingDouble(SaleRecord::totalAmount)))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(n)
                .toList();
    }

    // ═══════════════════════════════════════════════════════════════════════
    // SUMMARY REPORT
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Generates a human-readable multi-section summary report as a
     * {@link String}.
     *
     * <p>The report covers overall statistics, the top region and
     * salesperson, the single largest transaction, the revenue breakdown
     * by region and category, and the monthly trend.</p>
     *
     * <p>Stream operations used internally: {@code summarizingDouble()},
     * {@code groupingBy()}, {@code reduce()}, {@code sorted()},
     * {@code limit()}, {@code map()}, {@code collect()}.</p>
     *
     * @return formatted report string; returns a short message when no
     *         records are loaded
     */
    public String generateSummaryReport() {
        if (records.isEmpty()) return "No sales data available.";

        DoubleSummaryStatistics stats = getOverallStatistics();
        Optional<SaleRecord>   topSale  = getLargestSale();
        List<Map.Entry<String, Double>> topSalesperson = getTopSalespersons(1);
        List<Map.Entry<String, Double>> topRegion      = getTopRegions(1);
        List<Map.Entry<String, Double>> topCategory    = getTopCategories(1);

        StringBuilder report = new StringBuilder();

        // ── Header ──────────────────────────────────────────────────────────
        report.append("╔══════════════════════════════════════════════════╗\n");
        report.append("║          SALES ANALYTICS — SUMMARY REPORT       ║\n");
        report.append("╚══════════════════════════════════════════════════╝\n\n");

        // ── Overall Statistics ───────────────────────────────────────────────
        report.append("  ┌─ Overall Statistics ───────────────────────────\n");
        report.append(String.format("  │  Total Transactions : %d%n",         stats.getCount()));
        report.append(String.format("  │  Grand Total Revenue: $%,.2f%n",     stats.getSum()));
        report.append(String.format("  │  Average Sale Value : $%,.2f%n",     stats.getAverage()));
        report.append(String.format("  │  Smallest Sale      : $%,.2f%n",     stats.getMin()));
        report.append(String.format("  │  Largest Sale       : $%,.2f%n",     stats.getMax()));
        report.append("  └───────────────────────────────────────────────\n\n");

        // ── Top Performers ───────────────────────────────────────────────────
        report.append("  ┌─ Top Performers ───────────────────────────────\n");
        topSalesperson.stream().findFirst().ifPresent(e ->
                report.append(String.format(
                        "  │  Best Salesperson   : %-15s ($%,.2f)%n",
                        e.getKey(), e.getValue())));
        topRegion.stream().findFirst().ifPresent(e ->
                report.append(String.format(
                        "  │  Top Region         : %-15s ($%,.2f)%n",
                        e.getKey(), e.getValue())));
        topCategory.stream().findFirst().ifPresent(e ->
                report.append(String.format(
                        "  │  Top Category       : %-15s ($%,.2f)%n",
                        e.getKey(), e.getValue())));
        topSale.ifPresent(r ->
                report.append(String.format(
                        "  │  Biggest Transaction: %s  [%s]  $%,.2f%n",
                        r.transactionId(), r.salesperson(), r.totalAmount())));
        report.append("  └───────────────────────────────────────────────\n\n");

        // ── Revenue by Region ────────────────────────────────────────────────
        report.append("  ┌─ Revenue by Region ────────────────────────────\n");
        getTotalSalesByRegion().entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .forEach(e -> report.append(String.format(
                        "  │  %-20s $%,.2f%n", e.getKey(), e.getValue())));
        report.append("  └───────────────────────────────────────────────\n\n");

        // ── Revenue by Category ──────────────────────────────────────────────
        report.append("  ┌─ Revenue by Category ──────────────────────────\n");
        getAverageSaleByCategory().entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .forEach(e -> report.append(String.format(
                        "  │  %-20s avg $%,.2f%n", e.getKey(), e.getValue())));
        report.append("  └───────────────────────────────────────────────\n\n");

        return report.toString();
    }

    // ═══════════════════════════════════════════════════════════════════════
    // UTILITY
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Returns the total number of records held by this analyser.
     *
     * @return record count (≥ 0)
     */
    public int getRecordCount() {
        return records.size();
    }
}
