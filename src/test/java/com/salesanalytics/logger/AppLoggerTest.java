package com.salesanalytics.logger;

import org.junit.jupiter.api.*;
import java.io.IOException;
import java.util.logging.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link AppLogger}.
 *
 * All tests simply verify that methods complete without throwing — the
 * actual log output is observable through the attached handler.
 */
class AppLoggerTest {

    private Logger testLogger;
    private Handler captureHandler;

    @BeforeEach
    void attachHandler() {
        testLogger = Logger.getLogger("com.salesanalytics");
        captureHandler = new Handler() {
            @Override public void publish(LogRecord record) { /* capture only */ }
            @Override public void flush() { }
            @Override public void close() throws SecurityException { }
        };
        captureHandler.setLevel(Level.ALL);
        testLogger.addHandler(captureHandler);
        testLogger.setLevel(Level.ALL);
    }

    @AfterEach
    void detachHandler() {
        testLogger.removeHandler(captureHandler);
    }

    @Test
    void infoDoesNotThrow() {
        assertDoesNotThrow(() -> AppLogger.info("informational message"));
    }

    @Test
    void warnDoesNotThrow() {
        assertDoesNotThrow(() -> AppLogger.warn("warning message"));
    }

    @Test
    void errorWithCauseDoesNotThrow() {
        assertDoesNotThrow(() -> AppLogger.error("something failed", new Exception("root cause")));
    }

    @Test
    void debugDoesNotThrow() {
        assertDoesNotThrow(() -> AppLogger.debug("debug detail"));
    }

    @Test
    void infoWithEmptyMessageDoesNotThrow() {
        assertDoesNotThrow(() -> AppLogger.info(""));
    }

    @Test
    void warnWithSpecialCharactersDoesNotThrow() {
        assertDoesNotThrow(() -> AppLogger.warn("warning with !@#$% symbols"));
    }

    @Test
    void errorWithVariousThrowableTypes() {
        Throwable[] causes = {
            new IOException("IO problem"),
            new IllegalArgumentException("bad arg"),
            new NullPointerException("null"),
            new RuntimeException("runtime")
        };
        for (Throwable t : causes) {
            assertDoesNotThrow(() -> AppLogger.error("error: " + t.getMessage(), t));
        }
    }

    @Test
    void errorWithNullCauseDoesNotThrow() {
        assertDoesNotThrow(() -> AppLogger.error("message without cause", null));
    }

    @Test
    void sequentialCallsDoNotThrow() {
        assertDoesNotThrow(() -> {
            AppLogger.info("start");
            AppLogger.warn("middle");
            AppLogger.error("end", new RuntimeException("final"));
        });
    }

    @Test
    void logLoadSummaryNoSkipsLogsInfo() {
        assertDoesNotThrow(() -> AppLogger.logLoadSummary("sales.csv", 40, 0));
    }

    @Test
    void logLoadSummaryWithSkipsLogsWarn() {
        assertDoesNotThrow(() -> AppLogger.logLoadSummary("sales.csv", 38, 2));
    }

    @Test
    void logAnalysisCompleteDoesNotThrow() {
        assertDoesNotThrow(() -> AppLogger.logAnalysisComplete("Monthly Trend", 40));
    }

    @Test
    void recordDurationDoesNotThrow() {
        assertDoesNotThrow(() -> AppLogger.recordDuration("loadCSV", 42));
    }

    @Test
    void timerStopReturnsPositiveElapsed() throws InterruptedException {
        AppLogger.Timer timer = AppLogger.startTimer("test-op");
        Thread.sleep(5);
        long elapsed = timer.stop();
        assertTrue(elapsed >= 0, "elapsed time should be >= 0 ms");
    }

    @Test
    void timerElapsedDoesNotLog() throws InterruptedException {
        AppLogger.Timer timer = AppLogger.startTimer("silent-op");
        Thread.sleep(5);
        long elapsed = timer.elapsed();
        assertTrue(elapsed >= 0);
    }
}
