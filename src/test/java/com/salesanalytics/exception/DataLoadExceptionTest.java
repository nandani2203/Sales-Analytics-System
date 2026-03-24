package com.salesanalytics.exception;

import org.junit.jupiter.api.*;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link DataLoadException}.
 */
class DataLoadExceptionTest {

    @Test
    void constructorWithMessageStoresMessage() {
        String msg = "Failed to load CSV file";
        DataLoadException ex = new DataLoadException(msg);
        assertEquals(msg, ex.getMessage());
    }

    @Test
    void isSubclassOfIOException() {
        assertTrue(new DataLoadException("test") instanceof IOException);
    }

    @Test
    void constructorWithCauseStoresCause() {
        IOException cause = new IOException("underlying IO problem");
        DataLoadException ex = new DataLoadException("wrapper message", cause);
        assertEquals(cause, ex.getCause());
    }

    @Test
    void canBeThrownAndCaughtAsIOException() {
        assertThrows(IOException.class, () -> {
            throw new DataLoadException("caught as IOException");
        });
    }

    @Test
    void causedByNumberFormatException() {
        NumberFormatException nfe = new NumberFormatException("not a number");
        DataLoadException ex = new DataLoadException("line 5: " + nfe.getMessage(), nfe);
        assertNotNull(ex.getCause());
        assertTrue(ex.getMessage().contains("line 5"));
    }

    @Test
    void thrownAndCaughtDirectly() {
        assertThrows(DataLoadException.class, () -> {
            throw new DataLoadException("direct catch");
        });
    }
}
