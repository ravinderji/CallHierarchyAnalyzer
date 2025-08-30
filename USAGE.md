# Java Call Hierarchy Analyzer - Usage Guide

## Overview

The Java Call Hierarchy Analyzer is a powerful tool that analyzes method call hierarchies in Java applications using bytecode analysis. It helps developers understand the flow of method calls across different classes and packages.

## Features

- **Method Call Analysis**: Analyzes method calls within Java classes using bytecode
- **Package Filtering**: Filter analysis to specific packages
- **Two Analysis Modes**:
  - **Linked Mode**: Shows only methods directly linked to the source class
  - **All Mode**: Shows all methods in the call hierarchy
- **Excel Export**: Export results to Excel format with hierarchical structure
- **Maven Integration**: Automatic Maven dependency resolution
- **Command Line Interface**: Easy-to-use CLI for automation
- **Fluent API**: Builder pattern for programmatic usage

## Installation

### Prerequisites
- Java 11 or higher
- Maven 3.6+ (if analyzing Maven projects)

### Build from Source
```bash
git clone <repository-url>
cd call-hierarchy-analyzer
mvn clean install
```

## Usage

### 1. Command Line Interface

#### Basic Usage
```bash
java -jar call-hierarchy-analyzer.jar --class com.example.MyClass --packages com.example --pom /path/to/pom.xml
```

#### With Excel Export (Custom Filename)
```bash
java -jar call-hierarchy-analyzer.jar --class com.example.MyClass --packages com.example --pom /path/to/pom.xml --excel --output my-analysis.xlsx
```

#### Analyze All Methods with Excel Export
```bash
java -jar call-hierarchy-analyzer.jar --class com.example.MyClass --packages com.example --pom /path/to/pom.xml --mode all --excel --output complete-analysis.xlsx
```

#### Command Line Options

| Option | Description | Required | Default |
|--------|-------------|----------|---------|
| `--class` | Fully qualified class name to analyze | Yes | - |
| `--pom` | Path to POM file | Yes | - |
| `--packages` | Comma-separated package names to filter | No | All packages |
| `--maven-home` | Maven home directory | No | Auto-detected |
| `--jars` | Path to JAR directory | No | - |
| `--mode` | Analysis mode: `linked` or `all` | No | `linked` |
| `--excel` | Generate Excel output with custom filename | No | `false` |
| `--output` | Excel output filename (used with --excel) | No | `call_hierarchy.xlsx` |
| `--help` | Show help message | No | - |

### 2. Programmatic API Usage

#### Simple API Usage

```java
import main.codetumblr.callhierarchy.JCallHierarchy;

// Create analyzer instance
JCallHierarchy analyzer = new JCallHierarchy();

// Analyze linked methods only
analyzer.

        analyzeAndPrintOnlyLinkedMethodCalls(
    "com.example.MyClass",
            new String[] {
            "com.example"
        },
        "/path/to/pom.xml",
        null
        );

// Analyze all methods with Excel export
        analyzer.

        analyzeAndPrintAllMethodCalls(
    "com.example.MyClass",
            new String[] {
            "com.example"
        },
        null,  // Maven home (auto-detected)
        "/path/to/pom.xml",
        null,  // JAR path
        true   // Generate Excel
        );
```

#### Builder Pattern API (Recommended)

```java
import main.codetumblr.callhierarchy.JCallHierarchy;

// Analyze linked methods only
JCallHierarchy.builder()
    .

className("com.example.MyClass")
    .

packages("com.example","com.mycompany")
    .

pomFile("/path/to/pom.xml")
    .

generateExcel(true)
    .

analyzeLinkedOnly();

// Analyze all methods
JCallHierarchy.

builder()
    .

className("com.example.MyClass")
    .

packages("com.example")
    .

pomFile("/path/to/pom.xml")
    .

generateExcel(false)
    .

analyzeAll();
```

#### Get Results Programmatically

```java
import java.util.Map;

import codetumblr.callhierarchy.Record;

// Get linked methods as Map
Map<String, Record> linkedMethods = analyzer.getOnlyLinkedClassesAndMethods(
        "com.example.MyClass",
        new String[]{"com.example"},
        "/path/to/pom.xml",
        null
);

        // Get all traversed methods as Map
        Map<String, Record> allMethods = analyzer.getAllTraversedClassesAndMethods(
                "com.example.MyClass",
                new String[]{"com.example"},
                "/path/to/pom.xml",
                null
        );
```

#### Export to Excel
```java
// Export linked methods to Excel
analyzer.exportOnlyLinkedMethodCallsToExcel(
    "com.example.MyClass",
    new String[]{"com.example"},
    null,  // Maven home
    "/path/to/pom.xml",
    null,  // JAR path
    "my_call_hierarchy.xlsx"
);

// Export all methods to Excel
analyzer.exportAllMethodCallsToExcel(
    "com.example.MyClass",
    new String[]{"com.example"},
    null,
    "/path/to/pom.xml",
    null,
    "complete_hierarchy.xlsx"
);
```

## Output Formats

### Console Output (Default)
The tool prints a hierarchical view of method calls to console:
```
====================START============================

Caller:
|--L0 --> com.example.MyClass.mainMethod()

	|--L1 ---> com.example.service.UserService.getUser(String)
		|--L2 ---> com.example.repository.UserRepository.findById(String)
			|--L3 ---> com.example.database.DatabaseConnection.query(String)

====================END============================
```

### Excel Output (With --excel --output filename.xlsx)
Excel files contain the following columns:
- **Level**: Hierarchy level (0, 1, 2, ...)
- **Class Name**: Fully qualified class name
- **Method Name**: Method name
- **Full Signature**: Complete method signature with parameters
- **Next Immediate Linked Class**: Classes called by this method
- **Hierarchy**: Visual representation with indentation
- **Custom Filename**: User-specified via --output parameter
- **Location**: Generated in current working directory

## Analysis Modes

### Linked Mode (Default)
- Shows only methods directly linked to the source class
- Focuses on the core call path from the entry point
- Useful for understanding primary execution flow

### All Mode
- Shows all methods encountered during traversal
- Includes methods that may not be directly linked
- Provides comprehensive view of the entire call graph

## Package Filtering

Use package filtering to focus analysis on specific parts of your codebase:

```java
// Analyze only methods in specific packages
String[] packages = {"com.mycompany.core", "com.mycompany.service"};
analyzer.analyzeAndPrintOnlyLinkedMethodCalls(
    "com.mycompany.Main",
    packages,
    "/path/to/pom.xml",
    null
);
```

## Best Practices

1. **Use Package Filtering**: Always specify relevant packages to avoid analyzing third-party libraries
2. **Start with Linked Mode**: Begin analysis with linked mode for focused results
3. **Use Builder Pattern**: Prefer the builder pattern for cleaner, more readable code
4. **Export to Excel**: Use Excel export for detailed analysis and sharing results
5. **Maven Integration**: Ensure your POM file is accessible for proper dependency resolution

## Troubleshooting

### Common Issues

1. **ClassNotFoundException**: Ensure all dependencies are available in the classpath
2. **Maven Home Not Found**: Specify `--maven-home` or set `MAVEN_HOME` environment variable
3. **Permission Denied**: Ensure write permissions for Excel output directory
4. **OutOfMemoryError**: Increase JVM heap size with `-Xmx` parameter

### Debug Mode
Enable debug logging by adding to your log4j2.xml:
```xml
<Logger name="codetumblr.callhierarchy" level="DEBUG"/>
```

## Examples

### Analyzing a Spring Boot Application
```bash
java -jar analyzer.jar \
  --class com.example.Application \
  --packages com.example \
  --pom /path/to/spring-boot-project/pom.xml \
  --excel \
  --mode all \
  --output spring-boot-analysis.xlsx
```

### Analyzing Specific Service Layer
```java
JCallHierarchy.builder()
    .className("com.example.service.UserService")
    .packages("com.example.service", "com.example.repository")
    .pomFile("/path/to/pom.xml")
    .generateExcel(true)
    .analyzeLinkedOnly();
```

### Analyzing Multiple Classes Using Wrapper Pattern

When you need to analyze multiple classes together, create a wrapper class that acts as a facade to call all the entry points of your target classes:

#### 1. Create Wrapper Class
```java
package com.example.analysis;

/**
 * Wrapper class to analyze multiple classes together.
 * Acts as a facade for all entry points that need to be analyzed.
 */
public class CallHierarchyAnalysisWrapper {
    
    // Entry point method that calls all classes to be analyzed
    public void analyzeAllComponents() {
        // Call User Service entry points
        analyzeUserService();
        
        // Call Order Service entry points
        analyzeOrderService();
        
        // Call Payment Service entry points
        analyzePaymentService();
        
        // Call Notification Service entry points
        analyzeNotificationService();
    }
    
    private void analyzeUserService() {
        com.example.service.UserService userService = new com.example.service.UserService();
        userService.createUser("sample");
        userService.getUserById(1L);
        userService.updateUser(1L, "updated");
        userService.deleteUser(1L);
    }
    
    private void analyzeOrderService() {
        com.example.service.OrderService orderService = new com.example.service.OrderService();
        orderService.createOrder("order-123");
        orderService.processOrder("order-123");
        orderService.cancelOrder("order-123");
    }
    
    private void analyzePaymentService() {
        com.example.service.PaymentService paymentService = new com.example.service.PaymentService();
        paymentService.processPayment(100.0);
        paymentService.refundPayment("payment-123");
    }
    
    private void analyzeNotificationService() {
        com.example.service.NotificationService notificationService = new com.example.service.NotificationService();
        notificationService.sendEmail("user@example.com", "subject", "body");
        notificationService.sendSMS("+1234567890", "message");
    }
}
```

#### 2. Analyze the Wrapper Class
```bash
# Command line analysis of wrapper class
java -jar analyzer.jar \
  --class com.example.analysis.CallHierarchyAnalysisWrapper \
  --packages com.example \
  --pom /path/to/pom.xml \
  --excel \
  --mode all \
  --output multi-class-analysis.xlsx
```

#### 3. Programmatic Analysis
```java
// Using Builder Pattern
JCallHierarchy.builder()
    .className("com.example.analysis.CallHierarchyAnalysisWrapper")
    .packages("com.example.service", "com.example.repository", "com.example.util")
    .pomFile("/path/to/pom.xml")
    .generateExcel(true)
    .analyzeAll();

// Using Direct API
JCallHierarchy analyzer = new JCallHierarchy();
analyzer.analyzeAndPrintAllMethodCalls(
    "com.example.analysis.CallHierarchyAnalysisWrapper",
    new String[]{"com.example"},
    "/path/to/pom.xml",
    null,
    true  // Generate Excel
);
```

#### Benefits of Wrapper Pattern:
- **Comprehensive Analysis**: Analyze multiple classes and their interactions in a single run
- **Unified View**: Get a complete picture of how different components interact
- **Entry Point Control**: Define exactly which methods serve as entry points for analysis
- **Modular Organization**: Group related functionality for focused analysis
- **Batch Processing**: Analyze entire subsystems or modules together

#### Use Cases:
- **Microservice Analysis**: Analyze all services in a microservice architecture
- **Module Analysis**: Analyze all classes within a specific module or feature
- **Integration Testing**: Understand call flows across multiple integrated components
- **Refactoring Planning**: Identify dependencies before major refactoring efforts
- **Documentation**: Generate comprehensive documentation of system interactions

### Integration with CI/CD
```bash
#!/bin/bash
# Generate call hierarchy report in CI pipeline with build-specific filename
java -jar call-hierarchy-analyzer.jar \
  --class ${MAIN_CLASS} \
  --packages ${PACKAGE_FILTER} \
  --pom ${WORKSPACE}/pom.xml \
  --excel \
  --output "call-hierarchy-${BUILD_NUMBER}.xlsx"
```