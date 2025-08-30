package codetumblr.callhierarchy.main;

import java.util.Map;
import java.util.Arrays;

import codetumblr.callhierarchy.MethodCallAnalyzer;
import codetumblr.callhierarchy.Record;
import codetumblr.callhierarchy.maven.MavenClassLoader;
import codetumblr.callhierarchy.maven.MavenDependencyResolver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Java Call Hierarchy Analyzer - Open Source Tool
 * 
 * Analyzes method call hierarchies in Java applications using bytecode analysis.
 * Supports both API usage and command-line execution.
 * 
 * Features:
 * - Analyze method call hierarchies
 * - Filter by package names
 * - Export to Excel format
 * - Maven dependency resolution
 * - Command-line interface
 * 
 * @author Ravinderjeet Singh Nagpal
 * @version 2.0
 * @since 1.0
 */
public class JCallHierarchy {
    private static final Logger logger = LogManager.getLogger(JCallHierarchy.class);
    
    /**
     * Command line entry point for the Call Hierarchy Analyzer.
     * 
     * Usage:
     * java -jar call-hierarchy-analyzer.jar [OPTIONS]
     * 
     * Options:
     * --class <className>          Fully qualified class name to analyze (required)
     * --packages <pkg1,pkg2>       Comma-separated package names to filter
     * --pom <pomPath>              Path to POM file (required)
     * --maven-home <path>          Maven home directory (optional)
     * --jars <jarPath>             Path to JAR directory (optional)
     * --mode <linked|all>          Analysis mode: 'linked' or 'all' (default: linked)
     * --excel                      Generate Excel output with user-specified filename
     * --output <fileName>          Excel output filename (default: call_hierarchy.xlsx)
     * --help                       Show this help message
     * 
     * Excel Output:
     * When --excel is specified, generates Excel file with user-defined filename from --output.
     * Without --excel, outputs analysis results to console only.
     * 
     * Examples:
     * java -jar analyzer.jar --class com.example.MyClass --packages com.example --pom /path/to/pom.xml
     * java -jar analyzer.jar --class com.example.MyClass --packages com.example --pom /path/to/pom.xml --excel --output my-report.xlsx
     * java -jar analyzer.jar --class com.example.MyClass --packages com.example --pom /path/to/pom.xml --excel --mode all --output detailed-analysis.xlsx
     */
    public static void main(String[] args) {
        logger.debug("Starting Call Hierarchy Analyzer with {} arguments", args.length);
        logger.debug("Command line arguments: {}", Arrays.toString(args));
        
        if (args.length == 0 || Arrays.asList(args).contains("--help")) {
            logger.debug("No arguments provided or help requested, showing usage");
            printUsage();
            return;
        }
        
        try {
            logger.debug("Parsing command line arguments");
            CommandLineArgs cmdArgs = parseArgs(args);
            logger.debug("Parsed arguments - Class: {}, Mode: {}, Excel: {}, POM: {}", 
                cmdArgs.className, cmdArgs.mode, cmdArgs.generateExcel, cmdArgs.pomPath);
            logger.debug("Package filters: {}", Arrays.toString(cmdArgs.packages));
            
            JCallHierarchy analyzer = new JCallHierarchy();
            logger.debug("Created JCallHierarchy analyzer instance");
            
            if ("all".equals(cmdArgs.mode)) {
                logger.debug("Starting analysis in ALL mode");
                if (cmdArgs.generateExcel) {
                    analyzer.exportAllMethodCallsToExcel(
                        cmdArgs.className, cmdArgs.packages, cmdArgs.mavenHome, 
                        cmdArgs.pomPath, cmdArgs.jarPath, cmdArgs.outputFile
                    );
                } else {
                    analyzer.analyzeAndPrintAllMethodCalls(
                        cmdArgs.className, cmdArgs.packages, cmdArgs.mavenHome, 
                        cmdArgs.pomPath, cmdArgs.jarPath, false
                    );
                }
            } else {
                logger.debug("Starting analysis in LINKED mode");
                if (cmdArgs.generateExcel) {
                    analyzer.exportOnlyLinkedMethodCallsToExcel(
                        cmdArgs.className, cmdArgs.packages, cmdArgs.mavenHome, 
                        cmdArgs.pomPath, cmdArgs.jarPath, cmdArgs.outputFile
                    );
                } else {
                    analyzer.analyzeAndPrintOnlyLinkedMethodCalls(
                        cmdArgs.className, cmdArgs.packages, cmdArgs.mavenHome, 
                        cmdArgs.pomPath, cmdArgs.jarPath, false
                    );
                }
            }
            
            logger.info("Analysis completed successfully!");
        } catch (Exception e) {
            logger.error("Analysis failed: {}", e.getMessage(), e);
            logger.debug("Full stack trace for analysis failure", e);
            System.exit(1);
        }
    }
    
    private static void printUsage() {
        System.out.println("Java Call Hierarchy Analyzer v2.0");
        System.out.println("Usage: java -jar call-hierarchy-analyzer.jar [OPTIONS]");
        System.out.println();
        System.out.println("Required Options:");
        System.out.println("  --class <className>          Fully qualified class name to analyze");
        System.out.println("  --pom <pomPath>              Path to POM file");
        System.out.println();
        System.out.println("Optional Options:");
        System.out.println("  --packages <pkg1,pkg2>       Comma-separated package names to filter");
        System.out.println("  --maven-home <path>          Maven home directory");
        System.out.println("  --jars <jarPath>             Path to JAR directory");
        System.out.println("  --mode <linked|all>          Analysis mode (default: linked)");
        System.out.println("  --excel                      Generate Excel output with custom filename");
        System.out.println("  --output <fileName>          Excel output filename (default: call_hierarchy.xlsx)");
        System.out.println("  --help                       Show this help message");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  # Console output only");
        System.out.println("  java -jar analyzer.jar --class com.example.MyClass --packages com.example --pom /path/to/pom.xml");
        System.out.println("  # Excel output with custom filename");
        System.out.println("  java -jar analyzer.jar --class com.example.MyClass --packages com.example --pom /path/to/pom.xml --excel --output my-report.xlsx");
        System.out.println("  # All methods analysis with Excel export");
        System.out.println("  java -jar analyzer.jar --class com.example.MyClass --packages com.example --pom /path/to/pom.xml --excel --mode all --output detailed-analysis.xlsx");
    }
    
    private static CommandLineArgs parseArgs(String[] args) {
        logger.debug("Parsing {} command line arguments", args.length);
        CommandLineArgs cmdArgs = new CommandLineArgs();
        
        for (int i = 0; i < args.length; i++) {
            logger.debug("Processing argument {}: {}", i, args[i]);
            switch (args[i]) {
                case "--class":
                    cmdArgs.className = args[++i];
                    logger.debug("Set className to: {}", cmdArgs.className);
                    break;
                case "--packages":
                    cmdArgs.packages = args[++i].split(",");
                    logger.debug("Set packages to: {}", Arrays.toString(cmdArgs.packages));
                    break;
                case "--pom":
                    cmdArgs.pomPath = args[++i];
                    logger.debug("Set pomPath to: {}", cmdArgs.pomPath);
                    break;
                case "--maven-home":
                    cmdArgs.mavenHome = args[++i];
                    logger.debug("Set mavenHome to: {}", cmdArgs.mavenHome);
                    break;
                case "--jars":
                    cmdArgs.jarPath = args[++i];
                    logger.debug("Set jarPath to: {}", cmdArgs.jarPath);
                    break;
                case "--mode":
                    cmdArgs.mode = args[++i];
                    logger.debug("Set mode to: {}", cmdArgs.mode);
                    break;
                case "--excel":
                    cmdArgs.generateExcel = true;
                    logger.debug("Excel generation enabled");
                    break;
                case "--output":
                    cmdArgs.outputFile = args[++i];
                    logger.debug("Set outputFile to: {}", cmdArgs.outputFile);
                    break;
                default:
                    logger.warn("Unknown argument: {}", args[i]);
            }
        }
        
        logger.debug("Validating required parameters");
        if (cmdArgs.className == null || cmdArgs.pomPath == null) {
            logger.error("Missing required parameters - className: {}, pomPath: {}", 
                cmdArgs.className, cmdArgs.pomPath);
            throw new IllegalArgumentException("--class and --pom are required parameters");
        }
        
        logger.debug("Command line parsing completed successfully");
        return cmdArgs;
    }
    
    private static class CommandLineArgs {
        String className;
        String[] packages = new String[0];
        String pomPath;
        String mavenHome;
        String jarPath;
        String mode = "linked";
        boolean generateExcel = false;
        String outputFile = "call_hierarchy.xlsx";
    }
    
    /**
     * Analyzes and prints only the method calls that are directly linked to the source class.
     * This method focuses on the call hierarchy that is directly connected to the methods
     * of the specified class, filtering out unrelated method calls.
     *
     * @param className The fully qualified name of the Java class to analyze
     * @param filterPkgScan An array of package names to filter the analysis (only analyze classes within these packages)
     * @param pathMavenHome The path to the Maven home directory (optional, will be auto-detected if null)
     * @param pathDependencyPOM The path to the POM file of the project to analyze
     * @param pathDependencyJars The path to the directory containing the JAR files of the project (optional)
     * @param generateExcel Whether to generate Excel file (if true, generates "linked_call_hierarchy.xlsx")
     * @throws IllegalArgumentException If the class name is not provided
     */
    public void analyzeAndPrintOnlyLinkedMethodCalls(String className, String[] filterPkgScan, String pathMavenHome, String pathDependencyPOM, String pathDependencyJars, boolean generateExcel) {
        logger.debug("Starting analyzeAndPrintOnlyLinkedMethodCalls with parameters:");
        logger.debug("  className: {}", className);
        logger.debug("  filterPkgScan: {}", Arrays.toString(filterPkgScan));
        logger.debug("  pathMavenHome: {}", pathMavenHome);
        logger.debug("  pathDependencyPOM: {}", pathDependencyPOM);
        logger.debug("  pathDependencyJars: {}", pathDependencyJars);
        logger.debug("  generateExcel: {}", generateExcel);
        
        try {
            logger.debug("Validating className parameter");
            if (null == className) {
                logger.error("className parameter is null");
                throw new IllegalArgumentException("Qualified Class name must be provided");
            }
            
            if (null != className && className.contains(".class")) {
                logger.debug("Removing .class suffix from className: {}", className);
                className = className.replace(".class", "");
                logger.debug("Updated className: {}", className);
            }
            
            logger.debug("Creating class loader");
            MavenClassLoader loader = getClassLoader(pathMavenHome, pathDependencyPOM, pathDependencyJars);
            logger.debug("Class loader created successfully");
            
            logger.debug("Loading class: {}", className);
            Class<?> loadedClass = loader.loadClass(className);
            logger.debug("Class loaded successfully: {}", loadedClass.getName());
            
            // Handle null or empty package filters
            if (filterPkgScan == null) {
                logger.debug("Package filter is null, using empty array");
                filterPkgScan = new String[0];
            }
            
            logger.debug("Starting method call analysis for linked methods only");
            MethodCallAnalyzer.analyzeAndPrintOnlyLinkedMethodCalls(loadedClass, filterPkgScan, loader, Boolean.TRUE);
            logger.debug("Method call analysis completed");
            
            if (generateExcel) {
                logger.debug("Generating Excel export for linked methods");
                MethodCallAnalyzer.exportToExcel("linked_call_hierarchy.xlsx", true);
                logger.debug("Excel export completed: linked_call_hierarchy.xlsx");
            } else {
                logger.debug("Excel generation skipped (generateExcel=false)");
            }
            
            logger.debug("analyzeAndPrintOnlyLinkedMethodCalls completed successfully");
        } catch (Exception e) {
            logger.error("Failed to analyze and print only linked method calls: {}", e.getMessage());
            logger.debug("Exception details:", e);
            throw new RuntimeException("Analysis failed", e);
        }
    }
    
    /**
     * Analyzes and prints only the method calls that are directly linked to the source class.
     * This method focuses on the call hierarchy that is directly connected to the methods
     * of the specified class, filtering out unrelated method calls.
     *
     * @param className The fully qualified name of the Java class to analyze
     * @param filterPkgScan An array of package names to filter the analysis (only analyze classes within these packages)
     * @param pathMavenHome The path to the Maven home directory (optional, will be auto-detected if null)
     * @param pathDependencyPOM The path to the POM file of the project to analyze
     * @param pathDependencyJars The path to the directory containing the JAR files of the project (optional)
     * @throws IllegalArgumentException If the class name is not provided
     */
    public void analyzeAndPrintOnlyLinkedMethodCalls(String className, String[] filterPkgScan, String pathMavenHome, String pathDependencyPOM, String pathDependencyJars) {
        analyzeAndPrintOnlyLinkedMethodCalls(className, filterPkgScan, pathMavenHome, pathDependencyPOM, pathDependencyJars, false);
    }

    /**
     * Analyzes and prints only the method calls that are directly linked to the source class.
     * This method automatically detects the Maven home path.
     *
     * @param className The fully qualified name of the Java class to analyze
     * @param filterPkgScan An array of package names to filter the analysis (only analyze classes within these packages)
     * @param pathDependencyPOM The path to the POM file of the project to analyze
     * @param pathDependencyJars The path to the directory containing the JAR files of the project (optional)
     * @param generateExcel Whether to generate Excel file
     * @throws IllegalArgumentException If the class name is not provided
     */
    public void analyzeAndPrintOnlyLinkedMethodCalls(String className, String[] filterPkgScan, String pathDependencyPOM, String pathDependencyJars, boolean generateExcel) {
        analyzeAndPrintOnlyLinkedMethodCalls(className, filterPkgScan, null, pathDependencyPOM, pathDependencyJars, generateExcel);
    }
    
    /**
     * Analyzes and prints only the method calls that are directly linked to the source class.
     * This method automatically detects the Maven home path.
     *
     * @param className The fully qualified name of the Java class to analyze
     * @param filterPkgScan An array of package names to filter the analysis (only analyze classes within these packages)
     * @param pathDependencyPOM The path to the POM file of the project to analyze
     * @param pathDependencyJars The path to the directory containing the JAR files of the project (optional)
     * @throws IllegalArgumentException If the class name is not provided
     */
    public void analyzeAndPrintOnlyLinkedMethodCalls(String className, String[] filterPkgScan, String pathDependencyPOM, String pathDependencyJars) {
        analyzeAndPrintOnlyLinkedMethodCalls(className, filterPkgScan, null, pathDependencyPOM, pathDependencyJars, false);
    }
    
    /**
     * Analyzes and prints all method calls in the call hierarchy of the specified class.
     * This method provides a comprehensive view of all method calls, whether they are
     * directly linked to the source class or not.
     *
     * @param className The fully qualified name of the Java class to analyze
     * @param filterPackageScan An array of package names to filter the analysis (only analyze classes within these packages)
     * @param pathMavenHome The path to the Maven home directory (optional, will be auto-detected if null)
     * @param pathDependencyPOM The path to the POM file of the project to analyze
     * @param pathDependencyJars The path to the directory containing the JAR files of the project (optional)
     * @param generateExcel Whether to generate Excel file (if true, generates "all_call_hierarchy.xlsx")
     * @throws IllegalArgumentException If the class name is not provided
     */
    public void analyzeAndPrintAllMethodCalls(String className, String[] filterPackageScan, String pathMavenHome, String pathDependencyPOM, String pathDependencyJars, boolean generateExcel) {
        logger.debug("Starting analyzeAndPrintAllMethodCalls with parameters:");
        logger.debug("  className: {}", className);
        logger.debug("  filterPackageScan: {}", Arrays.toString(filterPackageScan));
        logger.debug("  pathMavenHome: {}", pathMavenHome);
        logger.debug("  pathDependencyPOM: {}", pathDependencyPOM);
        logger.debug("  pathDependencyJars: {}", pathDependencyJars);
        logger.debug("  generateExcel: {}", generateExcel);
        
        try {
            logger.debug("Validating className parameter");
            if (null == className) {
                logger.error("className parameter is null");
                throw new IllegalArgumentException("Qualified Class name must be provided");
            }
            
            if (null != className && className.contains(".class")) {
                logger.debug("Removing .class suffix from className: {}", className);
                className = className.replace(".class", "");
                logger.debug("Updated className: {}", className);
            }
            
            logger.debug("Creating class loader");
            MavenClassLoader loader = getClassLoader(pathMavenHome, pathDependencyPOM, pathDependencyJars);
            logger.debug("Class loader created successfully");
            
            logger.debug("Loading class: {}", className);
            Class<?> loadedClass = loader.loadClass(className);
            logger.debug("Class loaded successfully: {}", loadedClass.getName());
            
            // Handle null or empty package filters
            if (filterPackageScan == null) {
                logger.debug("Package filter is null, using empty array");
                filterPackageScan = new String[0];
            }
            
            logger.debug("Starting method call analysis for all methods");
            MethodCallAnalyzer.analyzeAndPrintAllMethodCalls(loadedClass, filterPackageScan, loader, Boolean.TRUE);
            logger.debug("Method call analysis completed");
            
            if (generateExcel) {
                logger.debug("Generating Excel export for all methods");
                MethodCallAnalyzer.exportToExcel("all_call_hierarchy.xlsx", false);
                logger.debug("Excel export completed: all_call_hierarchy.xlsx");
            } else {
                logger.debug("Excel generation skipped (generateExcel=false)");
            }
            
            logger.debug("analyzeAndPrintAllMethodCalls completed successfully");
        } catch (Exception e) {
            logger.error("Failed to analyze and print all method calls: {}", e.getMessage());
            logger.debug("Exception details:", e);
            throw new RuntimeException("Analysis failed", e);
        }
    }
    
    /**
     * Analyzes and prints all method calls in the call hierarchy of the specified class.
     * This method provides a comprehensive view of all method calls, whether they are
     * directly linked to the source class or not.
     *
     * @param className The fully qualified name of the Java class to analyze
     * @param filterPackageScan An array of package names to filter the analysis (only analyze classes within these packages)
     * @param pathMavenHome The path to the Maven home directory (optional, will be auto-detected if null)
     * @param pathDependencyPOM The path to the POM file of the project to analyze
     * @param pathDependencyJars The path to the directory containing the JAR files of the project (optional)
     * @throws IllegalArgumentException If the class name is not provided
     */
    public void analyzeAndPrintAllMethodCalls(String className, String[] filterPackageScan, String pathMavenHome, String pathDependencyPOM, String pathDependencyJars) {
        analyzeAndPrintAllMethodCalls(className, filterPackageScan, pathMavenHome, pathDependencyPOM, pathDependencyJars, false);
    }

    /**
     * Analyzes and prints all method calls in the call hierarchy of the specified class.
     * This method automatically detects the Maven home path.
     *
     * @param className The fully qualified name of the Java class to analyze
     * @param filterPackageScan An array of package names to filter the analysis (only analyze classes within these packages)
     * @param pathDependencyPOM The path to the POM file of the project to analyze
     * @param pathDependencyJars The path to the directory containing the JAR files of the project (optional)
     * @param generateExcel Whether to generate Excel file
     * @throws IllegalArgumentException If the class name is not provided
     */
    public void analyzeAndPrintAllMethodCalls(String className, String[] filterPackageScan, String pathDependencyPOM, String pathDependencyJars, boolean generateExcel) {
        analyzeAndPrintAllMethodCalls(className, filterPackageScan, null, pathDependencyPOM, pathDependencyJars, generateExcel);
    }
    
    /**
     * Analyzes and prints all method calls in the call hierarchy of the specified class.
     * This method automatically detects the Maven home path.
     *
     * @param className The fully qualified name of the Java class to analyze
     * @param filterPackageScan An array of package names to filter the analysis (only analyze classes within these packages)
     * @param pathDependencyPOM The path to the POM file of the project to analyze
     * @param pathDependencyJars The path to the directory containing the JAR files of the project (optional)
     * @throws IllegalArgumentException If the class name is not provided
     */
    public void analyzeAndPrintAllMethodCalls(String className, String[] filterPackageScan, String pathDependencyPOM, String pathDependencyJars) {
        analyzeAndPrintAllMethodCalls(className, filterPackageScan, null, pathDependencyPOM, pathDependencyJars, false);
    }
    
    /**
     * Analyzes the call hierarchy and returns a map of only the classes and methods
     * that are directly linked to the source class.
     *
     * @param className The fully qualified name of the Java class to analyze
     * @param filterPackageScan An array of package names to filter the analysis (only analyze classes within these packages)
     * @param pathMavenHome The path to the Maven home directory (optional, will be auto-detected if null)
     * @param pathDependencyPOM The path to the POM file of the project to analyze
     * @param pathDependencyJars The path to the directory containing the JAR files of the project (optional)
     * @return A map of class/method signatures to Record objects containing call hierarchy information,
     *         or null if an error occurs
     * @throws IllegalArgumentException If the class name is not provided
     */
    public Map<String, Record> getOnlyLinkedClassesAndMethods(String className, String[] filterPackageScan, String pathMavenHome, String pathDependencyPOM, String pathDependencyJars){
        logger.debug("Starting getOnlyLinkedClassesAndMethods with className: {}", className);
        logger.debug("Filter packages: {}", Arrays.toString(filterPackageScan));
        
        try {
            logger.debug("Validating className parameter");
            if (null == className) {
                logger.error("className parameter is null");
                throw new IllegalArgumentException("Qualified Class name must be provided");
            }
            
            if (null != className && className.contains(".class")) {
                logger.debug("Removing .class suffix from className: {}", className);
                className = className.replace(".class", "");
                logger.debug("Updated className: {}", className);
            }
            
            logger.debug("Creating class loader for analysis");
            MavenClassLoader loader = getClassLoader(pathMavenHome, pathDependencyPOM, pathDependencyJars);
            
            logger.debug("Loading class: {}", className);
            Class<?> loadedClass = loader.loadClass(className);
            logger.debug("Class loaded successfully: {}", loadedClass.getName());
            
            // Handle null or empty package filters
            if (filterPackageScan == null) {
                logger.debug("Package filter is null, using empty array");
                filterPackageScan = new String[0];
            }
            
            logger.debug("Analyzing linked method calls (no print output)");
            MethodCallAnalyzer.analyzeAndPrintOnlyLinkedMethodCalls(loadedClass, filterPackageScan, loader, Boolean.FALSE);
            
            logger.debug("Retrieving linked classes and methods from analyzer");
            Map<String, Record> result = MethodCallAnalyzer.getLinkedClassesAndMethods();
            logger.debug("Retrieved {} linked method records", result != null ? result.size() : 0);
            
            return result;
        } catch (Exception e) {
            logger.error("Failed to get only linked classes and methods: {}", e.getMessage());
            logger.debug("Exception details:", e);
            return null;
        }
    }

    /**
     * Analyzes the call hierarchy and returns a map of only the classes and methods
     * that are directly linked to the source class.
     * This method automatically detects the Maven home path.
     *
     * @param className The fully qualified name of the Java class to analyze
     * @param filterPackageScan An array of package names to filter the analysis (only analyze classes within these packages)
     * @param pathDependencyPOM The path to the POM file of the project to analyze
     * @param pathDependencyJars The path to the directory containing the JAR files of the project (optional)
     * @return A map of class/method signatures to Record objects containing call hierarchy information,
     *         or null if an error occurs
     * @throws IllegalArgumentException If the class name is not provided
     */
    public Map<String, Record> getOnlyLinkedClassesAndMethods(String className, String[] filterPackageScan, String pathDependencyPOM, String pathDependencyJars){
        return getOnlyLinkedClassesAndMethods(className, filterPackageScan, null, pathDependencyPOM, pathDependencyJars);
    }
    
    /**
     * Analyzes the call hierarchy and returns a map of all classes and methods
     * that are traversed during the analysis, whether they are directly linked to
     * the source class or not.
     *
     * @param className The fully qualified name of the Java class to analyze
     * @param filterPackageScan An array of package names to filter the analysis (only analyze classes within these packages)
     * @param pathMavenHome The path to the Maven home directory (optional, will be auto-detected if null)
     * @param pathDependencyPOM The path to the POM file of the project to analyze
     * @param pathDependencyJars The path to the directory containing the JAR files of the project (optional)
     * @return A map of class/method signatures to Record objects containing call hierarchy information,
     *         or null if an error occurs
     * @throws IllegalArgumentException If the class name is not provided
     */
    public Map<String, Record> getAllTraversedClassesAndMethods(String className, String[] filterPackageScan, String pathMavenHome, String pathDependencyPOM, String pathDependencyJars){
        logger.debug("Starting getAllTraversedClassesAndMethods with className: {}", className);
        logger.debug("Filter packages: {}", Arrays.toString(filterPackageScan));
        
        try {
            logger.debug("Validating className parameter");
            if (null == className) {
                logger.error("className parameter is null");
                throw new IllegalArgumentException("Qualified Class name must be provided");
            }
            
            if (null != className && className.contains(".class")) {
                logger.debug("Removing .class suffix from className: {}", className);
                className = className.replace(".class", "");
                logger.debug("Updated className: {}", className);
            }
            
            logger.debug("Creating class loader for analysis");
            MavenClassLoader loader = getClassLoader(pathMavenHome, pathDependencyPOM, pathDependencyJars);
            
            logger.debug("Loading class: {}", className);
            Class<?> loadedClass = loader.loadClass(className);
            logger.debug("Class loaded successfully: {}", loadedClass.getName());
            
            // Handle null or empty package filters
            if (filterPackageScan == null) {
                logger.debug("Package filter is null, using empty array");
                filterPackageScan = new String[0];
            }
            
            logger.debug("Analyzing all method calls (no print output)");
            MethodCallAnalyzer.analyzeAndPrintAllMethodCalls(loadedClass, filterPackageScan, loader, Boolean.FALSE);
            
            logger.debug("Retrieving all traversed classes and methods from analyzer");
            Map<String, Record> result = MethodCallAnalyzer.getAllTraversedClassesAndMethods();
            logger.debug("Retrieved {} traversed method records", result != null ? result.size() : 0);
            
            return result;
        } catch (Exception e) {
            logger.error("Failed to get all traversed classes and methods: {}", e.getMessage());
            logger.debug("Exception details:", e);
            return null;
        }
    }

    /**
     * Analyzes the call hierarchy and returns a map of all classes and methods
     * that are traversed during the analysis, whether they are directly linked to
     * the source class or not.
     * This method automatically detects the Maven home path.
     *
     * @param className The fully qualified name of the Java class to analyze
     * @param filterPackageScan An array of package names to filter the analysis (only analyze classes within these packages)
     * @param pathDependencyPOM The path to the POM file of the project to analyze
     * @param pathDependencyJars The path to the directory containing the JAR files of the project (optional)
     * @return A map of class/method signatures to Record objects containing call hierarchy information,
     *         or null if an error occurs
     * @throws IllegalArgumentException If the class name is not provided
     */
    public Map<String, Record> getAllTraversedClassesAndMethods(String className, String[] filterPackageScan, String pathDependencyPOM, String pathDependencyJars){
        return getAllTraversedClassesAndMethods(className, filterPackageScan, null, pathDependencyPOM, pathDependencyJars);
    }
    
    /**
     * Creates and returns a MavenClassLoader for loading classes from Maven dependencies.
     * This method handles the creation of a class loader that can load classes from
     * the specified Maven dependencies. If pathMavenHome is null, it will attempt to
     * automatically find the Maven home path.
     *
     * @param pathMavenHome The path to the Maven home directory (optional, will be auto-detected if null)
     * @param pathDependencyPOM The path to the POM file of the project to analyze
     * @param pathDependencyJars The path to the directory containing the JAR files of the project (optional)
     * @return A MavenClassLoader instance, or null if an error occurs
     * @throws RuntimeException If the class loader cannot be created or is invalid
     */
    private MavenClassLoader getClassLoader(String pathMavenHome, String pathDependencyPOM, String pathDependencyJars){
        logger.debug("Creating MavenClassLoader with parameters:");
        logger.debug("  pathMavenHome: {}", pathMavenHome);
        logger.debug("  pathDependencyPOM: {}", pathDependencyPOM);
        logger.debug("  pathDependencyJars: {}", pathDependencyJars);
        
        try {
            // If pathMavenHome is null, try to find it automatically
            String mavenHome = pathMavenHome;
            if (mavenHome == null) {
                logger.debug("Maven home not provided, attempting auto-detection");
                mavenHome = MavenDependencyResolver.findMavenHomePath();
                logger.debug("Auto-detected Maven home: {}", mavenHome);
            } else {
                logger.debug("Using provided Maven home: {}", mavenHome);
            }
            
            logger.debug("Creating MavenClassLoader instance");
            MavenClassLoader loader = new MavenClassLoader(mavenHome, pathDependencyPOM, pathDependencyJars);
            
            logger.debug("Validating class loader creation");
            if (null == loader) {
                logger.error("MavenClassLoader instance is null");
                throw new RuntimeException("Failed to create MavenClassLoader");
            }
            
            if (null == loader.getClassLoader()) {
                logger.error("ClassLoader from MavenClassLoader is null");
                throw new RuntimeException("Failed to get dependent jar class loader");
            }
            
            logger.debug("Setting context class loader");
            Thread.currentThread().setContextClassLoader(loader.getClassLoader());
            logger.debug("MavenClassLoader created and configured successfully");
            
            return loader;
        }catch (Exception e){
            logger.error("Failed to create class loader: {}", e.getMessage());
            logger.debug("Class loader creation exception details:", e);
            return null;
        }
    }
    
    /**
     * Exports only linked method calls to Excel file
     */
    public void exportOnlyLinkedMethodCallsToExcel(String className, String[] filterPackageScan, String pathMavenHome, String pathDependencyPOM, String pathDependencyJars, String excelFileName) {
        logger.debug("Starting exportOnlyLinkedMethodCallsToExcel with:");
        logger.debug("  className: {}", className);
        logger.debug("  excelFileName: {}", excelFileName);
        logger.debug("  filterPackageScan: {}", Arrays.toString(filterPackageScan));
        
        try {
            logger.debug("Validating className parameter");
            if (null == className) {
                logger.error("className parameter is null");
                throw new IllegalArgumentException("Qualified Class name must be provided");
            }
            
            if (className.contains(".class")) {
                logger.debug("Removing .class suffix from className: {}", className);
                className = className.replace(".class", "");
                logger.debug("Updated className: {}", className);
            }
            
            logger.debug("Creating class loader for Excel export");
            MavenClassLoader loader = getClassLoader(pathMavenHome, pathDependencyPOM, pathDependencyJars);
            
            logger.debug("Loading class: {}", className);
            Class<?> loadedClass = loader.loadClass(className);
            logger.debug("Class loaded successfully: {}", loadedClass.getName());
            
            // Handle null or empty package filters
            if (filterPackageScan == null) {
                logger.debug("Package filter is null, using empty array");
                filterPackageScan = new String[0];
            }
            
            logger.debug("Analyzing linked method calls for Excel export");
            MethodCallAnalyzer.analyzeAndPrintOnlyLinkedMethodCalls(loadedClass, filterPackageScan, loader, Boolean.FALSE);
            
            logger.debug("Exporting linked methods to Excel file: {}", excelFileName);
            MethodCallAnalyzer.exportToExcel(excelFileName, true);
            logger.debug("Excel export completed successfully");
        } catch (Exception e) {
            logger.error("Failed to export only linked method calls to Excel: {}", e.getMessage());
            logger.debug("Excel export exception details:", e);
        }
    }
    
    /**
     * Exports all method calls to Excel file
     */
    public void exportAllMethodCallsToExcel(String className, String[] filterPackageScan, String pathMavenHome, String pathDependencyPOM, String pathDependencyJars, String excelFileName) {
        logger.debug("Starting exportAllMethodCallsToExcel with:");
        logger.debug("  className: {}", className);
        logger.debug("  excelFileName: {}", excelFileName);
        logger.debug("  filterPackageScan: {}", Arrays.toString(filterPackageScan));
        
        try {
            logger.debug("Validating className parameter");
            if (null == className) {
                logger.error("className parameter is null");
                throw new IllegalArgumentException("Qualified Class name must be provided");
            }
            
            if (className.contains(".class")) {
                logger.debug("Removing .class suffix from className: {}", className);
                className = className.replace(".class", "");
                logger.debug("Updated className: {}", className);
            }
            
            logger.debug("Creating class loader for Excel export");
            MavenClassLoader loader = getClassLoader(pathMavenHome, pathDependencyPOM, pathDependencyJars);
            
            logger.debug("Loading class: {}", className);
            Class<?> loadedClass = loader.loadClass(className);
            logger.debug("Class loaded successfully: {}", loadedClass.getName());
            
            // Handle null or empty package filters
            if (filterPackageScan == null) {
                logger.debug("Package filter is null, using empty array");
                filterPackageScan = new String[0];
            }
            
            logger.debug("Analyzing all method calls for Excel export");
            MethodCallAnalyzer.analyzeAndPrintAllMethodCalls(loadedClass, filterPackageScan, loader, Boolean.FALSE);
            
            logger.debug("Exporting all methods to Excel file: {}", excelFileName);
            MethodCallAnalyzer.exportToExcel(excelFileName, false);
            logger.debug("Excel export completed successfully");
        } catch (Exception e) {
            logger.error("Failed to export all method calls to Excel: {}", e.getMessage());
            logger.debug("Excel export exception details:", e);
        }
    }
    
    /**
     * Builder pattern for easier API usage
     */
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private String className;
        private String[] packages = new String[0];
        private String pomPath;
        private String mavenHome;
        private String jarPath;
        private boolean generateExcel = false;
        private String excelFileName;
        
        public Builder className(String className) {
            this.className = className;
            return this;
        }
        
        public Builder packages(String... packages) {
            this.packages = packages;
            return this;
        }
        
        public Builder pomFile(String pomPath) {
            this.pomPath = pomPath;
            return this;
        }
        
        public Builder generateExcel(boolean generateExcel) {
            this.generateExcel = generateExcel;
            return this;
        }
        
        public void analyzeLinkedOnly() {
            logger.debug("Builder.analyzeLinkedOnly() called with:");
            logger.debug("  className: {}", className);
            logger.debug("  packages: {}", Arrays.toString(packages));
            logger.debug("  pomPath: {}", pomPath);
            logger.debug("  generateExcel: {}", generateExcel);
            
            JCallHierarchy analyzer = new JCallHierarchy();
            analyzer.analyzeAndPrintOnlyLinkedMethodCalls(className, packages, mavenHome, pomPath, jarPath, generateExcel);
        }
        
        public void analyzeAll() {
            logger.debug("Builder.analyzeAll() called with:");
            logger.debug("  className: {}", className);
            logger.debug("  packages: {}", Arrays.toString(packages));
            logger.debug("  pomPath: {}", pomPath);
            logger.debug("  generateExcel: {}", generateExcel);
            
            JCallHierarchy analyzer = new JCallHierarchy();
            analyzer.analyzeAndPrintAllMethodCalls(className, packages, mavenHome, pomPath, jarPath, generateExcel);
        }
    }
}
