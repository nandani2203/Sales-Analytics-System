package com.salesanalytics.logger;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Centralised logging and timing utilities for the Sales Analytics application.
 *
 * <p>Wraps Java's built-in {@link Logger} to provide concise, named log
 * methods and a lightweight {@link Timer} helper for measuring operation
 * durations. Replace or extend this class to integrate with an external
 * monitoring / metrics system if needed.</p>
 *
 * <p>All methods are {@code static} — this is a pure utility class and
 * cannot be instantiated.</p>
 */
public final class AppLogger {

    private static final Logger LOG = Logger.getLogger("com.salesanalytics");

    // Non-instantiable utility class
    private AppLogger() { }

    // ── Standard Log Levels ─────────────────────────────────────────────────

    /**
     * Logs an informational message (INFO level).
     *
     * @param message the message to log
     */
    public static void info(String message) {
        LOG.log(Level.INFO, message);
    }

    /**
     * Logs a warning message (WARNING level).
     *
     * @param message the warning to log
     */
    public static void warn(String message) {
        LOG.log(Level.WARNING, message);
    }

    /**
     * Logs a severe error together with its causing {@link Throwable} (SEVERE level).
     *
     * @param message human-readable description of what went wrong
     * @param cause   the exception or error that triggered this log entry
     */
    public static void error(String message, Throwable cause) {
        LOG.log(Level.SEVERE, message, cause);
    }

    /**
     * Logs a debug/diagnostic message (FINE level).
     *
     * <p>Debug messages are suppressed unless the logger's level is set to
     * {@link Level#FINE} or below.</p>
     *
     * @param message the debug message to log
     */
    public static void debug(String message) {
        LOG.log(Level.FINE, message);
    }

    // ── Performance Timing ──────────────────────────────────────────────────

    /**
     * Logs the duration of a completed operation.
     *
     * @param operationName descriptive name of the operation
     * @param durationMs    elapsed time in milliseconds
     */
    public static void recordDuration(String operationName, long durationMs) {
        if (durationMs >= 0) {
            info(String.format("[PERF] %s completed in %d ms", operationName, durationMs));
        }
    }

    /**
     * Creates a named {@link Timer} whose clock starts immediately.
     *
     * <pre>{@code
     *   AppLogger.Timer t = AppLogger.startTimer("loadCSV");
     *   // ... do work ...
     *   long ms = t.stop();   // logs duration automatically
     * }</pre>
     *
     * @param operationName descriptive label used in the log message
     * @return a running {@code Timer} instance
     */
    public static Timer startTimer(String operationName) {
        return new Timer(operationName);
    }

    /**
     * Lightweight stopwatch that logs elapsed time when {@link #stop()} is called.
     */
    public static class Timer {
        private final String name;
        private final long startTime;

        /**
         * Creates a timer and records the current system time.
         *
         * @param name label for this timer (used in log output)
         */
        public Timer(String name) {
            this.name = name;
            this.startTime = System.currentTimeMillis();
        }

        /**
         * Stops the timer, logs the elapsed duration, and returns it.
         *
         * @return elapsed time in milliseconds
         */
        public long stop() {
            long durationMs = System.currentTimeMillis() - startTime;
            recordDuration(name, durationMs);
            return durationMs;
        }

        /**
         * Returns the elapsed time in milliseconds without logging.
         *
         * @return milliseconds since this timer was started
         */
        public long elapsed() {
            return System.currentTimeMillis() - startTime;
        }
    }

    // ── Structured Event Logging ────────────────────────────────────────────

    /**
     * Logs a structured summary after loading records from a CSV source.
     *
     * <p>Uses WARNING level if any rows were skipped; INFO otherwise.</p>
     *
     * @param source      file path or classpath resource that was loaded
     * @param loaded      number of records successfully parsed
     * @param skipped     number of rows that were skipped due to errors
     */
    public static void logLoadSummary(String source, int loaded, int skipped) {
        String msg = String.format(
                "[LOADER] Finished reading '%s' — %d record(s) loaded, %d row(s) skipped",
                source, loaded, skipped);
        if (skipped > 0) {
            warn(msg);
        } else {
            info(msg);
        }
    }

    /**
     * Logs a structured completion event after an analysis operation.
     *
     * @param analysisType short label for the analysis (e.g. "Monthly Trend")
     * @param recordCount  number of records that were analysed
     */
    public static void logAnalysisComplete(String analysisType, int recordCount) {
        info(String.format("[ANALYSIS] '%s' finished — %d record(s) processed",
                analysisType, recordCount));
    }
}
