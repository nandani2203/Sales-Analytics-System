package com.salesanalytics.cli;

import com.salesanalytics.analyzer.SalesAnalyzer;
import com.salesanalytics.exception.DataLoadException;
import com.salesanalytics.loader.CsvSalesLoader;
import com.salesanalytics.logger.AppLogger;
import com.salesanalytics.model.SaleRecord;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;

/**
 * Entry point for the Sales Analytics application.
 *
 * <p>Loads sales data from a CSV file (or the bundled sample data if no
 * file is provided) and demonstrates every analytical operation available
 * in {@link SalesAnalyzer}.</p>
 *
 * <h2>Usage</h2>
 * <pre>
 *   java -jar SalesAnalytics.jar               # uses bundled sales_data.csv
 *   java -jar SalesAnalytics.jar /path/to.csv  # uses an external file
 * </pre>
 */
public class SalesAnalyticsApp {

    // ── Formatting constants ────────────────────────────────────────────────
    private static final String SEPARATOR =
            "══════════════════════════════════════════════════════════";
    private static final String THIN_LINE =
            "──────────────────────────────────────────────────────────";

    // ── Main ────────────────────────────────────────────────────────────────

    public static void main(String[] args) {

        printBanner();

        // ── Step 1: Load data ───────────────────────────────────────────────
        List<SaleRecord> records;
        try {
            if (args.length > 0) {
                System.out.println("  Loading data from file  : " + args[0]);
                records = CsvSalesLoader.loadFromFile(args[0]);
            } else {
                System.out.println("  Loading bundled sample data (sales_data.csv) ...");
                records = CsvSalesLoader.loadFromClasspath("/sales_data.csv");
            }
        } catch (DataLoadException ex) {
            AppLogger.error("Fatal: could not load sales data", ex);
            System.err.println("\n  [ERROR] " + ex.getMessage());
            System.err.println("  Usage : java -jar SalesAnalytics.jar [path/to/csv]");
            System.exit(1);
            return; // satisfy compiler
        }

        System.out.printf("  Records loaded          : %d%n%n", records.size());

        SalesAnalyzer analyzer = new SalesAnalyzer(records);

        // ── Step 2: Full summary report ─────────────────────────────────────
        section("FULL SUMMARY REPORT");
        System.out.println(analyzer.generateSummaryReport());

        // ── Step 3: Total sales by region ───────────────────────────────────
        section("TOTAL SALES BY REGION");
        Map<String, Double> byRegion = analyzer.getTotalSalesByRegion();
        byRegion.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .forEach(e -> System.out.printf("  %-20s  $%,.2f%n", e.getKey(), e.getValue()));
        System.out.println();

        // ── Step 4: Average sale by category ───────────────────────────────
        section("AVERAGE SALE VALUE BY CATEGORY");
        Map<String, Double> avgByCategory = analyzer.getAverageSaleByCategory();
        avgByCategory.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .forEach(e -> System.out.printf("  %-20s  avg $%,.2f%n", e.getKey(), e.getValue()));
        System.out.println();

        // ── Step 5: Descriptive stats by category (summarizingDouble) ───────
        section("DESCRIPTIVE STATISTICS BY CATEGORY  [uses summarizingDouble()]");
        Map<String, DoubleSummaryStatistics> statsByCategory =
                analyzer.getSalesSummaryByCategory();
        statsByCategory.forEach((cat, stats) -> {
            System.out.printf("  %-14s  count=%-4d  total=$%,.2f  avg=$%,.2f  "
                            + "min=$%,.2f  max=$%,.2f%n",
                    cat, stats.getCount(), stats.getSum(), stats.getAverage(),
                    stats.getMin(), stats.getMax());
        });
        System.out.println();

        // ── Step 6: Multi-dimensional grouping (region × category) ──────────
        section("REVENUE BREAKDOWN — REGION × CATEGORY  [nested groupingBy()]");
        Map<String, Map<String, Double>> regionByCat =
                analyzer.getTotalSalesByRegionAndCategory();
        regionByCat.forEach((region, catMap) -> {
            System.out.println("  " + region + ":");
            catMap.entrySet().stream()
                    .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                    .forEach(e -> System.out.printf(
                            "    %-20s  $%,.2f%n", e.getKey(), e.getValue()));
        });
        System.out.println();

        // ── Step 7: Multi-dimensional grouping (salesperson × category) ─────
        section("REVENUE BREAKDOWN — SALESPERSON × CATEGORY");
        Map<String, Map<String, Double>> personByCat =
                analyzer.getTotalSalesBySalespersonAndCategory();
        personByCat.forEach((person, catMap) -> {
            System.out.println("  " + person + ":");
            catMap.entrySet().stream()
                    .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                    .forEach(e -> System.out.printf(
                            "    %-20s  $%,.2f%n", e.getKey(), e.getValue()));
        });
        System.out.println();

        // ── Step 8: Top 5 salespersons ──────────────────────────────────────
        section("TOP 5 SALESPERSONS BY REVENUE");
        int rank = 1;
        for (Map.Entry<String, Double> entry : analyzer.getTopSalespersons(5)) {
            System.out.printf("  #%-2d  %-20s  $%,.2f%n",
                    rank++, entry.getKey(), entry.getValue());
        }
        System.out.println();

        // ── Step 9: Top 3 regions ───────────────────────────────────────────
        section("TOP 3 REGIONS BY REVENUE");
        rank = 1;
        for (Map.Entry<String, Double> entry : analyzer.getTopRegions(3)) {
            System.out.printf("  #%-2d  %-20s  $%,.2f%n",
                    rank++, entry.getKey(), entry.getValue());
        }
        System.out.println();

        // ── Step 10: Top categories ─────────────────────────────────────────
        section("TOP CATEGORIES BY REVENUE");
        rank = 1;
        for (Map.Entry<String, Double> entry : analyzer.getTopCategories(3)) {
            System.out.printf("  #%-2d  %-20s  $%,.2f%n",
                    rank++, entry.getKey(), entry.getValue());
        }
        System.out.println();

        // ── Step 11: Monthly sales trend ────────────────────────────────────
        section("MONTHLY SALES TREND  [TreeMap — sorted by YearMonth]");
        Map<YearMonth, Double> trend = analyzer.getMonthlySalesTrend();
        double runningTotal = 0;
        for (Map.Entry<YearMonth, Double> entry : trend.entrySet()) {
            runningTotal += entry.getValue();
            System.out.printf("  %s   monthly $%,10.2f   cumulative $%,12.2f%n",
                    entry.getKey(), entry.getValue(), runningTotal);
        }
        System.out.println();

        // ── Step 12: Filter by date range ───────────────────────────────────
        LocalDate rangeStart = LocalDate.of(2024, 1, 1);
        LocalDate rangeEnd   = LocalDate.of(2024, 6, 30);
        section("FILTER BY DATE RANGE: " + rangeStart + "  →  " + rangeEnd);

        List<SaleRecord> inRange = analyzer.getSalesByDateRange(rangeStart, rangeEnd);
        System.out.printf("  %d transaction(s) found%n", inRange.size());
        System.out.println();
        System.out.printf("  %-10s  %-20s  %-12s  %-16s  %s%n",
                "TXN ID", "Salesperson", "Region", "Category", "Amount");
        System.out.println("  " + THIN_LINE);
        inRange.forEach(r -> System.out.printf(
                "  %-10s  %-20s  %-12s  %-16s  $%,.2f%n",
                r.transactionId(), r.salesperson(),
                r.region(), r.productCategory(), r.totalAmount()));
        System.out.println();

        // ── Step 13: Filter by region ───────────────────────────────────────
        String regionFilter = "North";
        section("FILTER BY REGION: " + regionFilter);
        List<SaleRecord> northSales = analyzer.getSalesByRegion(regionFilter);
        System.out.printf("  %d transaction(s) in \"%s\"%n", northSales.size(), regionFilter);
        northSales.forEach(r -> System.out.printf(
                "  %-10s  %-20s  %-16s  $%,.2f%n",
                r.transactionId(), r.salesperson(),
                r.productCategory(), r.totalAmount()));
        System.out.println();

        // ── Step 14: Filter by category ─────────────────────────────────────
        String categoryFilter = "Electronics";
        section("FILTER BY CATEGORY: " + categoryFilter);
        List<SaleRecord> electronics = analyzer.getSalesByCategory(categoryFilter);
        System.out.printf("  %d \"%s\" transaction(s)%n",
                electronics.size(), categoryFilter);
        electronics.forEach(r -> System.out.printf(
                "  %-10s  %-12s  %-20s  qty=%-4d  $%,.2f%n",
                r.transactionId(), r.region(), r.salesperson(),
                r.quantity(), r.totalAmount()));
        System.out.println();

        // ── Step 15: Grand total via reduce() ───────────────────────────────
        section("GRAND TOTAL REVENUE  [uses reduce()]");
        double grandTotal = analyzer.getGrandTotalRevenue();
        System.out.printf("  Total across all %d records:  $%,.2f%n",
                analyzer.getRecordCount(), grandTotal);
        System.out.println();

        // ── Step 16: Largest single transaction via reduce() ────────────────
        section("LARGEST SINGLE TRANSACTION  [uses reduce()]");
        analyzer.getLargestSale().ifPresentOrElse(
                r -> System.out.printf(
                        "  %s  |  %s  |  %s  |  qty=%d  |  $%,.2f%n",
                        r.transactionId(), r.date(), r.salesperson(),
                        r.quantity(), r.totalAmount()),
                () -> System.out.println("  (no records)"));
        System.out.println();

        System.out.println(SEPARATOR);
        System.out.println("  Analysis complete. All operations executed successfully.");
        System.out.println(SEPARATOR);
    }

    // ── Formatting helpers ──────────────────────────────────────────────────

    /** Prints a bold section header with a separator line. */
    private static void section(String title) {
        System.out.println(SEPARATOR);
        System.out.println("  " + title);
        System.out.println(SEPARATOR);
    }

    /** Prints the application banner at startup. */
    private static void printBanner() {
        System.out.println();
        System.out.println(SEPARATOR);
        System.out.println("         SALES ANALYTICS APPLICATION  v2.0");
        System.out.println("         Powered by Java Streams API");
        System.out.println(SEPARATOR);
        System.out.println();
    }
}
