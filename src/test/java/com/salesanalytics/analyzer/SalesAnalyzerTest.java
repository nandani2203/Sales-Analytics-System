package com.salesanalytics.analyzer;

import com.salesanalytics.model.SaleRecord;
import org.junit.jupiter.api.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link SalesAnalyzer}.
 *
 * All tests use a small in-memory sample dataset built in {@link #setup()}.
 */
class SalesAnalyzerTest {

    private List<SaleRecord> sample;

    @BeforeEach
    void setup() {
        sample = List.of(
                new SaleRecord("T1", LocalDate.of(2024, 1, 1),
                        "North", "Alice", "Electronics", 1, 100, 100),
                new SaleRecord("T2", LocalDate.of(2024, 1, 2),
                        "South", "Bob",   "Clothing",    2,  50, 100),
                new SaleRecord("T3", LocalDate.of(2024, 2, 1),
                        "North", "Alice", "Electronics", 3, 200, 600)
        );
    }

    // ── Filtering ────────────────────────────────────────────────────────────

    @Test
    void dateRangeFilterReturnsCorrectCount() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sample);
        List<SaleRecord> result = analyzer.getSalesByDateRange(
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31));
        assertEquals(2, result.size());
    }

    @Test
    void dateRangeInvalidThrowsException() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sample);
        assertThrows(IllegalArgumentException.class, () ->
                analyzer.getSalesByDateRange(
                        LocalDate.of(2024, 2, 1), LocalDate.of(2024, 1, 1)));
    }

    @Test
    void filterByRegionCaseInsensitive() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sample);
        assertEquals(2, analyzer.getSalesByRegion("north").size());
        assertEquals(1, analyzer.getSalesByRegion("SOUTH").size());
    }

    @Test
    void filterByCategoryCaseInsensitive() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sample);
        assertEquals(2, analyzer.getSalesByCategory("electronics").size());
        assertEquals(1, analyzer.getSalesByCategory("CLOTHING").size());
    }

    // ── Grouping & Aggregation ───────────────────────────────────────────────

    @Test
    void totalSalesByRegionIsCorrect() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sample);
        Map<String, Double> map = analyzer.getTotalSalesByRegion();
        assertEquals(2, map.size());
        assertEquals(700.0, map.get("North"));
        assertEquals(100.0, map.get("South"));
    }

    @Test
    void averageSaleByCategoryIsCorrect() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sample);
        Map<String, Double> avg = analyzer.getAverageSaleByCategory();
        assertEquals(350.0, avg.get("Electronics")); // (100 + 600) / 2
        assertEquals(100.0, avg.get("Clothing"));
    }

    @Test
    void salesSummaryByCategoryHasCorrectStats() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sample);
        Map<String, DoubleSummaryStatistics> stats = analyzer.getSalesSummaryByCategory();
        DoubleSummaryStatistics elec = stats.get("Electronics");
        assertNotNull(elec);
        assertEquals(2, elec.getCount());
        assertEquals(700.0, elec.getSum());
        assertEquals(100.0, elec.getMin());
        assertEquals(600.0, elec.getMax());
    }

    @Test
    void multiDimensionalRegionCategoryAnalysis() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sample);
        Map<String, Map<String, Double>> result = analyzer.getTotalSalesByRegionAndCategory();
        assertEquals(2, result.size());
        assertTrue(result.containsKey("North"));
        assertEquals(700.0, result.get("North").get("Electronics"));
    }

    @Test
    void monthlySalesTrendIsSortedAndCorrect() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sample);
        Map<YearMonth, Double> trend = analyzer.getMonthlySalesTrend();
        assertEquals(2, trend.size());
        assertEquals(200.0, trend.get(YearMonth.of(2024, 1)));
        assertEquals(600.0, trend.get(YearMonth.of(2024, 2)));
        // Verify sorted order
        List<YearMonth> keys = new ArrayList<>(trend.keySet());
        assertEquals(YearMonth.of(2024, 1), keys.get(0));
        assertEquals(YearMonth.of(2024, 2), keys.get(1));
    }

    // ── Totals & Statistics ──────────────────────────────────────────────────

    @Test
    void grandTotalRevenueViaReduce() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sample);
        assertEquals(800.0, analyzer.getGrandTotalRevenue(), 0.001);
    }

    @Test
    void overallStatisticsAreAccurate() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sample);
        DoubleSummaryStatistics stats = analyzer.getOverallStatistics();
        assertEquals(3, stats.getCount());
        assertEquals(800.0, stats.getSum());
        assertEquals(100.0, stats.getMin());
        assertEquals(600.0, stats.getMax());
    }

    @Test
    void largestSaleFoundCorrectly() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sample);
        Optional<SaleRecord> largest = analyzer.getLargestSale();
        assertTrue(largest.isPresent());
        assertEquals(600.0, largest.get().totalAmount());
        assertEquals("T3", largest.get().transactionId());
    }

    @Test
    void largestSaleEmptyWhenNoRecords() {
        SalesAnalyzer analyzer = new SalesAnalyzer(List.of());
        assertFalse(analyzer.getLargestSale().isPresent());
    }

    // ── Top Performers ───────────────────────────────────────────────────────

    @Test
    void topSalespersonIsAlice() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sample);
        List<Map.Entry<String, Double>> tops = analyzer.getTopSalespersons(1);
        assertEquals(1, tops.size());
        assertEquals("Alice", tops.get(0).getKey());
        assertEquals(700.0, tops.get(0).getValue());
    }

    @Test
    void topSalespersonsWithZeroLimitReturnsEmpty() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sample);
        assertEquals(0, analyzer.getTopSalespersons(0).size());
    }

    @Test
    void topSalespersonsExceedingAvailableReturnsAll() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sample);
        assertEquals(2, analyzer.getTopSalespersons(100).size()); // only 2 unique salespersons
    }

    @Test
    void topRegionIsNorth() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sample);
        List<Map.Entry<String, Double>> topR = analyzer.getTopRegions(1);
        assertEquals("North", topR.get(0).getKey());
        assertEquals(700.0, topR.get(0).getValue());
    }

    @Test
    void topCategoryIsElectronics() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sample);
        List<Map.Entry<String, Double>> topC = analyzer.getTopCategories(1);
        assertEquals("Electronics", topC.get(0).getKey());
    }

    // ── Summary Report ───────────────────────────────────────────────────────

    @Test
    void summaryReportContainsKeyLabels() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sample);
        String report = analyzer.generateSummaryReport();
        assertTrue(report.contains("Total Transactions"));
        assertTrue(report.contains("Grand Total Revenue"));
        assertTrue(report.contains("Average Sale Value"));
        assertTrue(report.contains("Best Salesperson"));
        assertTrue(report.contains("Top Region"));
    }

    @Test
    void summaryReportForEmptyDataset() {
        SalesAnalyzer analyzer = new SalesAnalyzer(List.of());
        assertEquals("No sales data available.", analyzer.generateSummaryReport());
    }

    // ── Utility ──────────────────────────────────────────────────────────────

    @Test
    void recordCountIsCorrect() {
        assertEquals(3, new SalesAnalyzer(sample).getRecordCount());
        assertEquals(0, new SalesAnalyzer(List.of()).getRecordCount());
    }

    @Test
    void defensiveCopyProtectsAnalyzer() {
        List<SaleRecord> mutable = new ArrayList<>(sample);
        SalesAnalyzer analyzer = new SalesAnalyzer(mutable);
        mutable.clear();                         // mutate the original list
        assertEquals(3, analyzer.getRecordCount()); // analyzer is unaffected
    }
}
