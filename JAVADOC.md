# JavaDoc API Reference

## Overview

The Java Call Hierarchy Analyzer is a powerful tool for analyzing method call hierarchies in Java applications using bytecode analysis. This documentation provides comprehensive API reference for all classes and methods.

---

## Class: JCallHierarchy

**Package:** `codetumblr.callhierarchy.main`

**Full Name:** `codetumblr.callhierarchy.main.JCallHierarchy`

### Class Description

The `JCallHierarchy` class is the main entry point for the Java Call Hierarchy Analyzer tool. It provides comprehensive methods to analyze method call hierarchies in Java applications using bytecode analysis with Apache BCEL.

**Key Features:**
- Analyze method call hierarchies using Apache BCEL bytecode analysis
- Filter analysis by package names for focused results
- Export results to Excel format with custom filenames
- Support for Maven dependency resolution and auto-detection
- Command-line interface for automation and CI/CD integration
- Fluent builder pattern API for programmatic usage
- Two analysis modes: linked (focused) and all (comprehensive)

**Since:** Version 1.0  
**Author:** Ravinderjeet Singh Nagpal  
**Version:** 2.0

---

## Constructor

### JCallHierarchy()
```java
public JCallHierarchy()
```
Creates a new instance of the JCallHierarchy analyzer with default settings.

---

## Static Methods

### main(String[] args)
```java
public static void main(String[] args)
```

**Description:** Command line entry point for the Call Hierarchy Analyzer with comprehensive option support.

**Parameters:**
- `args` - Command line arguments array

**Command Line Usage:**
```bash
java -jar call-hierarchy-analyzer.jar [OPTIONS]
```

**Available Options:**
- `--class <className>` - Fully qualified class name to analyze (required)
- `--packages <pkg1,pkg2>` - Comma-separated package names to filter analysis
- `--pom <pomPath>` - Path to POM file for Maven dependency resolution (required)
- `--maven-home <path>` - Maven home directory (optional, auto-detected if not provided)
- `--jars <jarPath>` - Path to JAR directory (optional)
- `--mode <linked|all>` - Analysis mode: 'linked' for focused analysis or 'all' for comprehensive (default: linked)
- `--excel` - Generate Excel output with user-specified filename
- `--output <fileName>` - Excel output filename when used with --excel (default: call_hierarchy.xlsx)
- `--help` - Show detailed help message

**Excel Output Behavior:**
- **Console only**: No `--excel` flag outputs results to console
- **Excel with custom filename**: `--excel --output myfile.xlsx` creates Excel file with specified name
- **Excel with default filename**: `--excel` without `--output` uses `call_hierarchy.xlsx`
- **File location**: All Excel files are generated in the current working directory

**Examples:**
```bash
# Console output only
java -jar analyzer.jar --class com.example.MyClass --packages com.example --pom /path/to/pom.xml

# Excel output with custom filename
java -jar analyzer.jar --class com.example.MyClass --packages com.example --pom /path/to/pom.xml --excel --output my-analysis.xlsx

# All methods analysis with Excel export
java -jar analyzer.jar --class com.example.MyClass --packages com.example --pom /path/to/pom.xml --excel --mode all --output complete-analysis.xlsx

# CI/CD integration with build number
java -jar analyzer.jar --class ${MAIN_CLASS} --packages ${PACKAGES} --pom ${WORKSPACE}/pom.xml --excel --output "hierarchy-${BUILD_NUMBER}.xlsx"
```

**Throws:**
- `IllegalArgumentException` - If required parameters (--class, --pom) are missing
- `RuntimeException` - If analysis fails due to class loading, Maven resolution, or bytecode analysis errors

### builder()
```java
public static Builder builder()
```

**Description:** Creates a new Builder instance for fluent API usage with method chaining.

**Returns:** A new `Builder` instance for configuring analysis parameters

**Example:**
```java
JCallHierarchy.builder()
    .className("com.example.MyClass")
    .packages("com.example", "com.mycompany")
    .pomFile("/path/to/pom.xml")
    .generateExcel(true)
    .analyzeLinkedOnly();
```

---

## Instance Methods

### analyzeAndPrintOnlyLinkedMethodCalls

#### Method 1: Full Parameters with Excel Option
```java
public void analyzeAndPrintOnlyLinkedMethodCalls(
    String className, 
    String[] filterPkgScan, 
    String pathMavenHome, 
    String pathDependencyPOM, 
    String pathDependencyJars, 
    boolean generateExcel
)
```

**Description:** Analyzes and prints only the method calls that are directly linked to the source class. This method focuses on the call hierarchy that is directly connected to the methods of the specified class, filtering out unrelated method calls for a focused view.

**Parameters:**
- `className` - The fully qualified name of the Java class to analyze (e.g., "com.example.MyClass")
- `filterPkgScan` - An array of package names to filter the analysis (null or empty array analyzes all packages)
- `pathMavenHome` - The path to the Maven home directory (optional, will be auto-detected if null)
- `pathDependencyPOM` - The path to the POM file of the project to analyze
- `pathDependencyJars` - The path to the directory containing the JAR files of the project (optional)
- `generateExcel` - Whether to generate Excel file (if true, generates "linked_call_hierarchy.xlsx")

**Note:** When called from command line, Excel files use custom filenames specified via `--output` parameter.

**Throws:**
- `IllegalArgumentException` - If the class name is null or empty
- `RuntimeException` - If analysis fails due to class loading, Maven resolution, or bytecode analysis errors

**Example:**
```java
JCallHierarchy analyzer = new JCallHierarchy();
analyzer.analyzeAndPrintOnlyLinkedMethodCalls(
    "com.example.service.UserService",
    new String[]{"com.example.service", "com.example.repository"},
    null,  // Auto-detect Maven home
    "/path/to/pom.xml",
    null,  // No additional JARs
    true   // Generate Excel with default filename
);
```

#### Method 2: Without Excel Option
```java
public void analyzeAndPrintOnlyLinkedMethodCalls(
    String className, 
    String[] filterPkgScan, 
    String pathMavenHome, 
    String pathDependencyPOM, 
    String pathDependencyJars
)
```

**Description:** Same as Method 1 but without Excel generation (generateExcel = false). Results are printed to console only.

#### Method 3: Auto-detect Maven Home with Excel Option
```java
public void analyzeAndPrintOnlyLinkedMethodCalls(
    String className, 
    String[] filterPkgScan, 
    String pathDependencyPOM, 
    String pathDependencyJars, 
    boolean generateExcel
)
```

**Description:** Same as Method 1 but automatically detects Maven home directory using environment variables or common installation paths.

#### Method 4: Auto-detect Maven Home without Excel Option
```java
public void analyzeAndPrintOnlyLinkedMethodCalls(
    String className, 
    String[] filterPkgScan, 
    String pathDependencyPOM, 
    String pathDependencyJars
)
```

**Description:** Simplest version with auto-detected Maven home and console output only.

### analyzeAndPrintAllMethodCalls

#### Method 1: Full Parameters with Excel Option
```java
public void analyzeAndPrintAllMethodCalls(
    String className, 
    String[] filterPackageScan, 
    String pathMavenHome, 
    String pathDependencyPOM, 
    String pathDependencyJars, 
    boolean generateExcel
)
```

**Description:** Analyzes and prints all method calls in the call hierarchy of the specified class. This method provides a comprehensive view of all method calls, whether they are directly linked to the source class or not, including transitive calls.

**Parameters:**
- `className` - The fully qualified name of the Java class to analyze
- `filterPackageScan` - An array of package names to filter the analysis
- `pathMavenHome` - The path to the Maven home directory (optional)
- `pathDependencyPOM` - The path to the POM file of the project to analyze
- `pathDependencyJars` - The path to the directory containing the JAR files (optional)
- `generateExcel` - Whether to generate Excel file (if true, generates "all_call_hierarchy.xlsx")

**Note:** When called from command line, Excel files use custom filenames specified via `--output` parameter.

**Throws:**
- `IllegalArgumentException` - If the class name is not provided
- `RuntimeException` - If analysis fails

#### Method 2-4: Overloaded versions
Similar overloaded versions as `analyzeAndPrintOnlyLinkedMethodCalls` with the same parameter combinations and behaviors.

### getOnlyLinkedClassesAndMethods

#### Method 1: Full Parameters
```java
public Map<String, Record> getOnlyLinkedClassesAndMethods(
    String className, 
    String[] filterPackageScan, 
    String pathMavenHome, 
    String pathDependencyPOM, 
    String pathDependencyJars
)
```

**Description:** Analyzes the call hierarchy and returns a map of only the classes and methods that are directly linked to the source class. This method performs analysis without printing results, allowing programmatic access to the call hierarchy data.

**Parameters:**
- `className` - The fully qualified name of the Java class to analyze
- `filterPackageScan` - An array of package names to filter the analysis
- `pathMavenHome` - The path to the Maven home directory (optional)
- `pathDependencyPOM` - The path to the POM file of the project to analyze
- `pathDependencyJars` - The path to the directory containing the JAR files (optional)

**Returns:** A map of class/method signatures to Record objects containing call hierarchy information, or null if an error occurs

**Throws:**
- `IllegalArgumentException` - If the class name is not provided

#### Method 2: Auto-detect Maven Home
```java
public Map<String, Record> getOnlyLinkedClassesAndMethods(
    String className, 
    String[] filterPackageScan, 
    String pathDependencyPOM, 
    String pathDependencyJars
)
```

**Description:** Same as Method 1 but automatically detects Maven home directory.

### getAllTraversedClassesAndMethods

#### Method 1: Full Parameters
```java
public Map<String, Record> getAllTraversedClassesAndMethods(
    String className, 
    String[] filterPackageScan, 
    String pathMavenHome, 
    String pathDependencyPOM, 
    String pathDependencyJars
)
```

**Description:** Analyzes the call hierarchy and returns a map of all classes and methods that are traversed during the analysis, whether they are directly linked to the source class or not.

**Parameters:**
- `className` - The fully qualified name of the Java class to analyze
- `filterPackageScan` - An array of package names to filter the analysis
- `pathMavenHome` - The path to the Maven home directory (optional)
- `pathDependencyPOM` - The path to the POM file of the project to analyze
- `pathDependencyJars` - The path to the directory containing the JAR files (optional)

**Returns:** A map of class/method signatures to Record objects containing call hierarchy information, or null if an error occurs

**Throws:**
- `IllegalArgumentException` - If the class name is not provided

#### Method 2: Auto-detect Maven Home
```java
public Map<String, Record> getAllTraversedClassesAndMethods(
    String className, 
    String[] filterPackageScan, 
    String pathDependencyPOM, 
    String pathDependencyJars
)
```

**Description:** Same as Method 1 but automatically detects Maven home directory.

### exportOnlyLinkedMethodCallsToExcel
```java
public void exportOnlyLinkedMethodCallsToExcel(
    String className, 
    String[] filterPackageScan, 
    String pathMavenHome, 
    String pathDependencyPOM, 
    String pathDependencyJars, 
    String excelFileName
)
```

**Description:** Exports only linked method calls to Excel file with custom filename.

**Parameters:**
- `className` - The fully qualified name of the Java class to analyze
- `filterPackageScan` - An array of package names to filter the analysis
- `pathMavenHome` - The path to the Maven home directory (optional)
- `pathDependencyPOM` - The path to the POM file of the project to analyze
- `pathDependencyJars` - The path to the directory containing the JAR files (optional)
- `excelFileName` - Custom filename for the Excel output

### exportAllMethodCallsToExcel
```java
public void exportAllMethodCallsToExcel(
    String className, 
    String[] filterPackageScan, 
    String pathMavenHome, 
    String pathDependencyPOM, 
    String pathDependencyJars, 
    String excelFileName
)
```

**Description:** Exports all method calls to Excel file with custom filename.

**Parameters:** Same as `exportOnlyLinkedMethodCallsToExcel`

---

## Builder Pattern API

### Builder Class

The Builder class provides a fluent API for configuring and executing call hierarchy analysis.

#### Methods

##### className(String className)
```java
public Builder className(String className)
```
Sets the fully qualified class name to analyze.

##### packages(String... packages)
```java
public Builder packages(String... packages)
```
Sets the package names to filter the analysis.

##### pomFile(String pomPath)
```java
public Builder pomFile(String pomPath)
```
Sets the path to the POM file.

##### generateExcel(boolean generateExcel)
```java
public Builder generateExcel(boolean generateExcel)
```
Enables or disables Excel generation.

##### analyzeLinkedOnly()
```java
public void analyzeLinkedOnly()
```
Executes analysis for only linked methods.

##### analyzeAll()
```java
public void analyzeAll()
```
Executes analysis for all methods.

**Example Usage:**
```java
JCallHierarchy.builder()
    .className("com.example.service.UserService")
    .packages("com.example.service", "com.example.repository")
    .pomFile("/path/to/pom.xml")
    .generateExcel(true)
    .analyzeLinkedOnly();
```

---

## Class: MethodCallAnalyzer

**Package:** `codetumblr.callhierarchy`

**Full Name:** `codetumblr.callhierarchy.MethodCallAnalyzer`

### Class Description

MethodCallAnalyzer is the core class responsible for analyzing Java bytecode to identify method call hierarchies. It uses the Apache BCEL (Byte Code Engineering Library) to parse and analyze Java class files, extracting method call information and building a call graph.

**Key Features:**
- Analyze method calls within a Java class
- Filter method calls based on package names
- Generate a call graph showing the hierarchy of method calls
- Differentiate between linked and all method calls
- Export results to Excel format

**Author:** Ravinderjeet Singh Nagpal  
**Version:** 1.0

### Static Methods

#### analyzeAndPrintOnlyLinkedMethodCalls
```java
public static void analyzeAndPrintOnlyLinkedMethodCalls(
    Class<?> loadedClass, 
    String[] filterPackage, 
    MavenClassLoader classLoader, 
    Boolean printHierarchy
) throws Exception
```

**Description:** Analyzes and prints the call hierarchy of a given Java class, identifies method calls, and generates a call graph of only directly linked methods (non-transitive) to source/main class.

**Parameters:**
- `loadedClass` - The loaded class object of the source/main input Java class to analyze
- `filterPackage` - The package names to filter method calls. Only method calls within these packages will be analyzed
- `classLoader` - The class loader to load the Java class
- `printHierarchy` - Whether to print the hierarchy to console

#### analyzeAndPrintAllMethodCalls
```java
public static void analyzeAndPrintAllMethodCalls(
    Class<?> loadedClass, 
    String[] filterPackage, 
    MavenClassLoader classLoader, 
    Boolean printHierarchy
) throws Exception
```

**Description:** Analyzes and prints the call hierarchy of a given Java class, identifies method calls, and generates a call graph of all methods (linked or non-linked i.e. transitive as well) to source/main class.

**Parameters:** Same as `analyzeAndPrintOnlyLinkedMethodCalls`

#### getLinkedClassesAndMethods
```java
public static Map<String, Record> getLinkedClassesAndMethods()
```

**Description:** Returns the map of linked classes and methods. This map contains only the methods that are directly linked to the source class.

**Returns:** A map of class/method signatures to Record objects containing call hierarchy information

#### getAllTraversedClassesAndMethods
```java
public static Map<String, Record> getAllTraversedClassesAndMethods()
```

**Description:** Returns the map of all traversed classes and methods. This map contains all methods that were traversed during the analysis, whether they are directly linked to the source class or not.

**Returns:** A map of class/method signatures to Record objects containing call hierarchy information

#### exportToExcel
```java
public static void exportToExcel(String fileName, boolean useLinkedOnly)
```

**Description:** Exports call hierarchy to Excel file with specified filename.

**Parameters:**
- `fileName` - The name of the Excel file to create
- `useLinkedOnly` - Whether to export only linked methods (true) or all methods (false)

**Excel Structure:**
- **Level**: Hierarchy level (0, 1, 2, ...)
- **Class Name**: Fully qualified class name
- **Method Name**: Method name
- **Full Signature**: Complete method signature
- **Next Immediate Linked Class**: Called classes
- **Hierarchy**: Visual representation with indentation

---

## Class: Record

**Package:** `codetumblr.callhierarchy`

**Full Name:** `codetumblr.callhierarchy.Record`

### Class Description

The Record class represents a node in the method call hierarchy graph. Each Record instance contains information about a method call, including the caller class, caller method, arguments, and the level in the call hierarchy.

**Author:** Ravinderjeet Singh Nagpal  
**Version:** 1.0

### Constructor

#### Record(String callerClass, String callerMethod, String argument, int level)
```java
public Record(String callerClass, String callerMethod, String argument, int level)
```

**Description:** Constructs a new Record object representing a method in the call hierarchy.

**Parameters:**
- `callerClass` - The fully qualified name of the class containing the method
- `callerMethod` - The name of the method
- `argument` - The string representation of the method arguments
- `level` - The level in the call hierarchy (0 for entry points, increasing for nested calls)

### Methods

#### getSignature()
```java
public String getSignature()
```
Returns the fully qualified signature of the method.

#### getCalledRecords()
```java
public Set<Record> getCalledRecords()
```
Returns the set of methods called by this method.

#### getLevel()
```java
public int getLevel()
```
Returns the level of this method in the call hierarchy.

#### getCallerClass()
```java
public String getCallerClass()
```
Returns the fully qualified name of the class containing this method.

#### getCallerMethod()
```java
public String getCallerMethod()
```
Returns the name of this method.

#### getArguments()
```java
public String getArguments()
```
Returns the string representation of this method's arguments.

#### addCalledRecord(Record calledRecord)
```java
public void addCalledRecord(Record calledRecord)
```
Adds a called method to this method's set of called methods.

---

## Usage Examples

### Basic Console Analysis
```java
JCallHierarchy analyzer = new JCallHierarchy();
analyzer.analyzeAndPrintOnlyLinkedMethodCalls(
    "com.example.MyClass",
    new String[]{"com.example"},
    "/path/to/pom.xml",
    null
);
```

### Excel Export with Custom Filename
```java
JCallHierarchy analyzer = new JCallHierarchy();
analyzer.exportOnlyLinkedMethodCallsToExcel(
    "com.example.MyClass",
    new String[]{"com.example"},
    null,
    "/path/to/pom.xml",
    null,
    "my-analysis.xlsx"
);
```

### Builder Pattern Usage
```java
JCallHierarchy.builder()
    .className("com.example.service.UserService")
    .packages("com.example.service", "com.example.repository")
    .pomFile("/path/to/pom.xml")
    .generateExcel(true)
    .analyzeLinkedOnly();
```

### Programmatic Data Access
```java
JCallHierarchy analyzer = new JCallHierarchy();
Map<String, Record> results = analyzer.getOnlyLinkedClassesAndMethods(
    "com.example.MyClass",
    new String[]{"com.example"},
    "/path/to/pom.xml",
    null
);

// Process results
for (Record record : results.values()) {
    System.out.println("Method: " + record.getSignature());
    System.out.println("Level: " + record.getLevel());
    System.out.println("Called methods: " + record.getCalledRecords().size());
}
```

---

## Performance Considerations

- **Memory Usage**: Large codebases may require increased heap memory (`-Xmx4g`)
- **Analysis Time**: Complex call hierarchies may take several minutes to analyze
- **Package Filtering**: Use specific package filters to reduce analysis scope and improve performance
- **Excel Export**: Large datasets may result in large Excel files; consider filtering for focused analysis

---

## Error Handling

All methods throw appropriate exceptions:
- `IllegalArgumentException` - For invalid or missing required parameters
- `RuntimeException` - For analysis failures, class loading issues, or Maven resolution problems
- `IOException` - For file system operations during Excel export

---

## Integration Examples

### Spring Boot Application
```java
// Analyze Spring Boot application
JCallHierarchy.builder()
    .className("com.example.Application")
    .packages("com.example")
    .pomFile("/path/to/spring-boot-project/pom.xml")
    .generateExcel(true)
    .analyzeAll();
```

### CI/CD Pipeline Integration
```bash
#!/bin/bash
# Generate call hierarchy report in pipeline
java -jar call-hierarchy-analyzer.jar \
  --class ${MAIN_CLASS} \
  --packages ${PACKAGE_FILTER} \
  --pom ${WORKSPACE}/pom.xml \
  --excel \
  --output "call-hierarchy-${BUILD_NUMBER}.xlsx"
```

### Maven Integration
```xml
<plugin>
    <groupId>org.codehaus.mojo</groupId>
    <artifactId>exec-maven-plugin</artifactId>
    <configuration>
        <mainClass>codetumblr.callhierarchy.main.JCallHierarchy</mainClass>
        <args>
            <arg>--class</arg>
            <arg>com.example.MyClass</arg>
            <arg>--packages</arg>
            <arg>com.example</arg>
            <arg>--pom</arg>
            <arg>${project.basedir}/pom.xml</arg>
            <arg>--excel</arg>
            <arg>--output</arg>
            <arg>analysis-report.xlsx</arg>
        </args>
    </configuration>
</plugin>
```

---

## Troubleshooting

### Common Issues

1. **ClassNotFoundException**: Ensure all dependencies are in the classpath and POM file is correct
2. **OutOfMemoryError**: Increase heap size with `-Xmx` parameter
3. **Maven Home Not Found**: Specify Maven home explicitly or ensure MAVEN_HOME environment variable is set
4. **Empty Results**: Check package filters and ensure target class contains method calls within filtered packages
5. **Excel File Not Created**: Verify write permissions in the target directory

### Debug Logging

Enable debug logging by configuring log4j2.xml:
```xml
<Logger name="codetumblr.callhierarchy" level="DEBUG"/>
```

---

## Testing

### JUnit Test Suite

The Java Call Hierarchy Analyzer includes a comprehensive JUnit 4 test suite with 21 test cases covering all functionality:

#### Test Categories

**Positive Test Cases:**
```java
@Test
public void testAnalyzeLinkedMethodCallsWithoutExcel()
@Test
public void testAnalyzeLinkedMethodCallsWithExcel()
@Test
public void testAnalyzeAllMethodCallsWithoutExcel()
@Test
public void testAnalyzeAllMethodCallsWithExcel()
```

**Data Retrieval Tests:**
```java
@Test
public void testGetOnlyLinkedClassesAndMethods()
@Test
public void testGetAllTraversedClassesAndMethods()
```

**Excel Export Tests:**
```java
@Test
public void testExportLinkedMethodsToExcel()
@Test
public void testExportAllMethodsToExcel()
```

**Builder Pattern Tests:**
```java
@Test
public void testBuilderAnalyzeLinkedOnly()
@Test
public void testBuilderAnalyzeAll()
```

**Error Handling Tests:**
```java
@Test(expected = RuntimeException.class)
public void testNullClassNameThrowsException()
@Test(expected = RuntimeException.class)
public void testInvalidClassNameThrowsException()
@Test(expected = RuntimeException.class)
public void testInvalidPomPathThrowsException()
```

**Edge Case Tests:**
```java
@Test
public void testEmptyPackageFilter()
@Test
public void testNullPackageFilter()
@Test
public void testClassNameWithClassSuffix()
@Test
public void testMultiplePackageFilters()
```

**Performance Tests:**
```java
@Test(timeout = 60000) // 60 seconds timeout
public void testPerformance()
```

**Integration Tests:**
```java
@Test
public void testCompleteWorkflowLinked()
@Test
public void testCompleteWorkflowAll()
```

#### Running Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=JCallHierarchyTest

# Run with debug logging
mvn test -Dlog4j.configurationFile=src/main/resources/log4j2.xml
```

#### Test Coverage

- ✅ **API Methods**: All public methods tested with valid and invalid inputs
- ✅ **Excel Export**: File creation, content validation, and custom filenames
- ✅ **Builder Pattern**: Fluent API functionality and method chaining
- ✅ **Error Scenarios**: Exception handling for null/invalid parameters
- ✅ **Package Filtering**: Null, empty, and multiple package scenarios
- ✅ **Performance**: 60-second timeout validation for large codebases
- ✅ **Integration**: End-to-end workflow testing
- ✅ **Maven Integration**: POM file processing and dependency resolution

---

**Last Updated:** 2025  
**Documentation Version:** 2.0