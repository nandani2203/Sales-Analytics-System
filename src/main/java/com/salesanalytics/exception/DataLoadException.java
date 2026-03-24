package com.salesanalytics.exception;

import java.io.IOException;

/**
 * Thrown when sales data cannot be loaded or parsed from a CSV source.
 *
 * <p>Extends {@link IOException} so callers can catch it as a checked
 * I/O failure without needing a separate catch clause.</p>
 *
 * <p>Usage examples:
 * <pre>{@code
 *   // File is missing
 *   throw new DataLoadException("CSV file not found: " + path);
 *
 *   // Wrap a lower-level cause
 *   throw new DataLoadException("Could not read resource: " + name, ioEx);
 * }</pre>
 * </p>
 */
public class DataLoadException extends IOException {

    /**
     * Constructs a {@code DataLoadException} with the given detail message.
     *
     * @param message human-readable description of the failure
     */
    public DataLoadException(String message) {
        super(message);
    }

    /**
     * Constructs a {@code DataLoadException} with a detail message and
     * an underlying cause.
     *
     * @param message human-readable description of the failure
     * @param cause   the lower-level exception that triggered this one
     */
    public DataLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
