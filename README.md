# SalesAnalytics

A Java application for analyzing sales transaction CSV files using the Streams API.
The codebase is organized into packages by responsibility to enable easy feature
development and testing.

## Directory layout

```
src/
└── main/
    ├── java/com/salesanalytics/
    │   ├── model/       # immutable data record (SaleRecord)
    │   ├── loader/      # CSV parsing — filesystem and classpath (CsvSalesLoader)
    │   ├── analyzer/    # pure Streams analytics engine (SalesAnalyzer)
    │   ├── cli/         # command-line entry point (SalesAnalyticsApp)
    │   ├── exception/   # application-specific exceptions (DataLoadException)
    │   └── logger/      # structured logging and timing utilities (AppLogger)
    └── resources/       # bundled CSV dataset (sales_data.csv)
```

Tests mirror the same packages under `src/test/java`.

## Testing

**75 comprehensive unit tests** covering:

- **SaleRecordTest** (18 tests)  
  Validates record construction, field validation, equality, and edge cases (zero values, large numbers, null fields)

- **CsvSalesLoaderTest** (20 tests)  
  CSV parsing, malformed rows, file I/O, blank lines, invalid formats, extra/missing columns, large numbers, whitespace trimming

- **SalesAnalyzerTest** (22 tests)  
  Total/average calculations, filtering, ranking, date ranges, monthly trends, multi-dimensional analysis, defensive copying, descriptive statistics

- **DataLoadExceptionTest** (6 tests)  
  Exception construction, inheritance, cause chains, throwable behavior

- **AppLoggerTest** (15 tests)  
  Logging methods, different message types, exception handling, null safety, timer behaviour

Run tests with:
```bash
mvn test
```

## Build

This project uses **Maven**.

### Prerequisites
- Java 17 or later
- Maven 3.6+ (optional — see "Without Maven" below)

### Compile

```bash
mvn clean compile
```

### Run tests

```bash
mvn test
```

### Build executable JAR

```bash
mvn package
```

This produces `target/SalesAnalytics-2.0.0.jar` — a shaded/fat JAR
with all dependencies included.

## Build Without Maven

If you don't have Maven installed, you can compile and run with plain Java commands:

### Compile

```bash
# Create output directory
mkdir out

# Compile all Java files

# On Windows PowerShell:
$files = Get-ChildItem -Recurse -Filter "*.java" src\main\java | Select-Object -ExpandProperty FullName
javac -encoding UTF-8 -d out $files

# On Windows Command Prompt:
for /r src\main\java %f in (*.java) do javac -d out "%f"

# On Linux/Mac:
javac -d out $(find src/main/java -name "*.java")
```

> **Note (PowerShell):** Do not use `ForEach-Object { javac ... }` — it compiles
> files one by one and causes `cannot find symbol` errors. Collect all paths into
> `$files` first and pass them to a single `javac` call as shown above.

### Run

```bash
# Copy the bundled CSV to output directory

# On Windows PowerShell / Command Prompt:
Copy-Item src\main\resources\sales_data.csv out\
# or: copy src\main\resources\sales_data.csv out\

# On Linux/Mac:
cp src/main/resources/sales_data.csv out/

# Run the application
java -cp out com.salesanalytics.cli.SalesAnalyticsApp
```

### Run from custom CSV

```bash
java -cp out com.salesanalytics.cli.SalesAnalyticsApp /path/to/your/data.csv
```

### Run tests (requires JUnit 5 on classpath)

```bash
# Download JUnit standalone JAR

# On Linux/Mac:
mkdir -p lib
curl -L -o lib/junit-standalone.jar `
  https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.10.1/junit-platform-console-standalone-1.10.1.jar

# On Windows PowerShell:
mkdir -p lib
Invoke-WebRequest -Uri "https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.10.1/junit-platform-console-standalone-1.10.1.jar" -OutFile "lib\junit-standalone.jar"

# On Windows Command Prompt:
mkdir lib
powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.10.1/junit-platform-console-standalone-1.10.1.jar' -OutFile 'lib\junit-standalone.jar'"
```

```bash
# Compile test sources

# On Windows PowerShell:
$testFiles = Get-ChildItem -Recurse -Filter "*.java" src\test\java | Select-Object -ExpandProperty FullName
javac -cp "out;lib\junit-standalone.jar" -d out $testFiles

# On Windows Command Prompt:
javac -cp "out;lib\junit-standalone.jar" -d out ^
  src\test\java\com\salesanalytics\model\*.java ^
  src\test\java\com\salesanalytics\loader\*.java ^
  src\test\java\com\salesanalytics\analyzer\*.java ^
  src\test\java\com\salesanalytics\exception\*.java ^
  src\test\java\com\salesanalytics\logger\*.java

# On Linux/Mac:
javac -cp "out:lib/junit-standalone.jar" -d out \
  src/test/java/com/salesanalytics/model/*.java \
  src/test/java/com/salesanalytics/loader/*.java \
  src/test/java/com/salesanalytics/analyzer/*.java \
  src/test/java/com/salesanalytics/exception/*.java \
  src/test/java/com/salesanalytics/logger/*.java
```

```bash
# Run tests

# On Windows PowerShell / Command Prompt:
java -cp "out;lib\junit-standalone.jar" org.junit.platform.console.ConsoleLauncher --class-path out --scan-classpath --details=verbose

# On Linux/Mac:
java -cp "out:lib/junit-standalone.jar" org.junit.platform.console.ConsoleLauncher --class-path out --scan-classpath --details=verbose
```

Or simply use Maven for testing, which handles dependencies automatically.

## Usage

### From bundled data (default)

```bash
java -jar target/SalesAnalytics-2.0.0.jar
```

Output:
```
══════════════════════════════════════════════════════════
         SALES ANALYTICS APPLICATION  v2.0
         Powered by Java Streams API
══════════════════════════════════════════════════════════

  Loading bundled sample data (sales_data.csv) ...
  Records loaded          : 40

  ┌─ Overall Statistics ───────────────────────────
  │  Total Transactions : 40
  │  Grand Total Revenue: $43,509.41
  │  Average Sale Value : $1,087.74
  │  Smallest Sale      : $249.88
  │  Largest Sale       : $2,499.99
  └───────────────────────────────────────────────
  ...
```

### From a custom CSV file

```bash
java -jar target/SalesAnalytics-2.0.0.jar /path/to/your/data.csv
```

## CSV Format

The expected CSV format (with headers):

```
transactionId,date,region,salesperson,productCategory,quantity,unitPrice[,totalAmount]
TXN001,2024-01-05,North,Alice Johnson,Electronics,2,599.99,1199.98
TXN002,2024-01-08,South,Bob Smith,Clothing,5,49.99
```

- **transactionId** (string): Unique transaction ID
- **date** (ISO 8601 format: `YYYY-MM-DD`): Transaction date
- **region** (string): Geographic region
- **salesperson** (string): Name of the sales representative
- **productCategory** (string): Product category
- **quantity** (integer ≥ 0): Units sold
- **unitPrice** (double ≥ 0): Price per unit
- **totalAmount** (double ≥ 0, optional): Total sale amount; computed as `quantity × unitPrice`
  if omitted

Malformed rows are skipped with a warning — the loader never fails the entire load.

## Features

### SalesAnalyzer

Provides methods for analyzing a collection of `SaleRecord` objects using Java Streams:

- **Filtering**: by date range, region, or product category
- **Aggregation**: total and average sales by region, category, or salesperson
- **Statistics**: full descriptive stats (count, sum, min, max, avg) per category via `summarizingDouble`
- **Multi-dimensional grouping**: nested `groupingBy` for region × category and salesperson × category
- **Top performers**: top N salespersons, regions, and categories by total revenue
- **Trends**: monthly sales trend sorted chronologically via `TreeMap`
- **Totals**: grand total revenue via `reduce`
- **Reporting**: formatted summary report with statistics and top performers

### AppLogger

Structured logging and performance tracking:

```java
// Simple logging
AppLogger.info("Processing started");
AppLogger.warn("Skipping malformed row");
AppLogger.error("Fatal load failure", exception);
AppLogger.debug("Detailed diagnostic info");

// Performance tracking
AppLogger.Timer timer = AppLogger.startTimer("Data import");
// … do work …
timer.stop();  // logs: "[PERF] Data import completed in 1234 ms"

// Structured events
AppLogger.logLoadSummary("sales_data.csv", 40, 0);   // [LOADER] 40 loaded, 0 skipped
AppLogger.logAnalysisComplete("Monthly Trend", 40);  // [ANALYSIS] finished — 40 records
```

### Error Handling

Application-specific exceptions:

- **DataLoadException**: Raised when loading or parsing a CSV source fails (file not
  found, unreadable classpath resource)
- **IllegalArgumentException**: Raised when `SaleRecord` validation fails (null/blank
  fields, negative amounts, wrong column count, invalid date or number format)

## Testing

The project includes comprehensive unit tests:

- `SaleRecordTest`: Validation of record construction (blank fields, negative
  amounts, null inputs, large values, equality)
- `CsvSalesLoaderTest`: CSV parsing (valid/malformed rows, 7- and 8-column formats,
  computed totalAmount, edge cases, missing resources)
- `SalesAnalyzerTest`: Filtering, aggregation, summary statistics, multi-dimensional
  grouping, top-N ranking, and summary report logic

Run all tests:

```bash
mvn test
```

Run a specific test class:

```bash
mvn test -Dtest=SaleRecordTest
mvn test -Dtest=CsvSalesLoaderTest
mvn test -Dtest=SalesAnalyzerTest
mvn test -Dtest=AppLoggerTest
mvn test -Dtest=DataLoadExceptionTest
```

## Example: Custom Analysis

```java
import com.salesanalytics.model.SaleRecord;
import com.salesanalytics.loader.CsvSalesLoader;
import com.salesanalytics.analyzer.SalesAnalyzer;
import com.salesanalytics.logger.AppLogger;

import java.time.LocalDate;
import java.util.List;

public class MyAnalysis {
    public static void main(String[] args) throws Exception {
        // Load data
        List<SaleRecord> records = CsvSalesLoader.loadFromFile("data.csv");
        AppLogger.info("Loaded " + records.size() + " records");

        // Analyze
        SalesAnalyzer analyzer = new SalesAnalyzer(records);

        // Filter by date
        List<SaleRecord> q1Sales = analyzer.getSalesByDateRange(
            LocalDate.of(2024, 1, 1),
            LocalDate.of(2024, 3, 31)
        );
        AppLogger.info("Q1 transactions: " + q1Sales.size());

        // Top regions
        analyzer.getTopRegions(3).forEach(e ->
            System.out.println(e.getKey() + ": $" + e.getValue())
        );

        // Full summary
        System.out.println(analyzer.generateSummaryReport());
    }
}
```

## Development

### Adding a new feature

1. Create a new class or method in the appropriate package under `com/salesanalytics/`.
2. Add unit tests in `src/test/java/com/salesanalytics/`.
3. Update `AppLogger` calls and error handling as needed.
4. Run `mvn test` and `mvn package` to verify.

### Code style

- Use Java records for immutable value objects.
- Validate inputs in constructors; never allow invalid objects.
- Use `List.copyOf()` to return immutable lists.
- Log with `AppLogger` using appropriate levels (`debug` for diagnostics, `info` for
  normal flow, `warn` for skipped rows, `error` for fatal failures).

## Dependencies

- **JUnit 5.10** (test scope)

See [pom.xml](pom.xml) for versions and details.

## License

This project is provided as-is for educational purposes.