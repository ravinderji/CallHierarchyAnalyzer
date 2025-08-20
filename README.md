# Call Hierarchy Analyzer

A Java-based tool for analyzing method call hierarchies in Java applications. This project helps developers understand the call graph of their applications by tracing method calls and generating a visual representation of the call hierarchy.

## Overview

The Call Hierarchy Analyzer is designed to analyze Java classes and their method calls, creating a comprehensive call graph that shows how methods are connected across different classes. This tool is particularly useful for:

- Understanding complex codebases
- Analyzing dependencies between classes and methods
- Identifying potential refactoring opportunities
- Visualizing the flow of execution in a Java application

## Features

- **Method Call Analysis**: Analyzes method calls within Java classes
- **Filtered Package Scanning**: Ability to filter analysis to specific packages
- **Maven Integration**: Resolves and loads Maven dependencies automatically
- **Two Analysis Modes**:
  - **Linked Method Calls**: Shows only methods that are directly linked to the source class
  - **All Method Calls**: Shows all methods in the call hierarchy, whether directly linked or not
- **Hierarchical Output**: Displays the call hierarchy with level indicators for easy visualization

## Project Structure

```
├── src/main/java/codetumblr/poc/callhierarchy/
│   ├── main/
│   │   └── JCallHierarchy.java       # Main entry point for the analyzer
│   ├── maven/
│   │   ├── MavenClassLoader.java     # Handles loading classes from Maven dependencies
│   │   └── MavenDependencyResolver.java # Resolves Maven dependencies
│   ├── MethodCallAnalyzer.java       # Core analysis logic
│   └── Record.java                   # Data structure for storing call information
```

## How It Works

The analyzer uses the Apache BCEL (Byte Code Engineering Library) to analyze Java bytecode and identify method calls. It then builds a call graph based on these calls, organizing them into a hierarchical structure.

1. **Class Loading**: The tool loads the specified Java class using the MavenClassLoader
2. **Bytecode Analysis**: It analyzes the bytecode of the loaded class to identify method calls
3. **Call Graph Construction**: It constructs a call graph based on the identified method calls
4. **Output Generation**: It generates a hierarchical output showing the call graph

## Usage

To use the Call Hierarchy Analyzer, you need to provide:

1. The fully qualified name of the Java class to analyze
2. An array of package names to filter the analysis (optional)
3. The path to the Maven home directory
4. The path to the POM file of the project to analyze
5. The path to the directory containing the JAR files of the project (optional)

### Example

```java
JCallHierarchy analyzer = new JCallHierarchy();
String className = "com.example.MyClass";
String[] filterPackages = {"com.example"};
String mavenHomePath = "/path/to/maven";
String pomPath = "/path/to/pom.xml";
String jarPath = "/path/to/jars";

// Analyze and print only linked method calls
analyzer.analyzeAndPrintOnlyLinkedMethodCalls(className, filterPackages, mavenHomePath, pomPath, jarPath);

// Analyze and print all method calls
analyzer.analyzeAndPrintAllMethodCalls(className, filterPackages, mavenHomePath, pomPath, jarPath);

// Get only linked classes and methods as a Map
Map<String, Record> linkedClassesAndMethods = analyzer.getOnlyLinkedClassesAndMethods(className, filterPackages, mavenHomePath, pomPath, jarPath);

// Get all traversed classes and methods as a Map
Map<String, Record> allTraversedClassesAndMethods = analyzer.getAllTraversedClassesAndMethods(className, filterPackages, mavenHomePath, pomPath, jarPath);
```

## Dependencies

The project relies on the following dependencies:

- Apache BCEL (6.7.0): For bytecode analysis
- Maven Core (3.9.5): For parsing POM files
- Maven Invoker (3.2.0): For invoking Maven commands
- Reflections (0.9.12): For reflection-based operations
- JUnit: For testing

## Building the Project

The project uses Maven for dependency management and building. To build the project, run:

```bash
mvn clean install
```

## License

This project is open-source and available under the [MIT License](LICENSE).

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.