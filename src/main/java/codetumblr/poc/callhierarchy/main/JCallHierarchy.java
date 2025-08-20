package codetumblr.poc.callhierarchy.main;

import java.util.Map;

import codetumblr.poc.callhierarchy.MethodCallAnalyzer;
import codetumblr.poc.callhierarchy.Record;
import codetumblr.poc.callhierarchy.maven.MavenClassLoader;
import codetumblr.poc.callhierarchy.maven.MavenDependencyResolver;


/**
 * JCallHierarchy is the main entry point for the Call Hierarchy Analyzer tool.
 * This class provides methods to analyze method call hierarchies in Java classes,
 * with options to filter by package and to display either all method calls or only
 * those directly linked to the source class.
 *
 * @author Ravinderjeet Singh Nagpal
 * @version 1.0
 */
public class JCallHierarchy {
    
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
        try {
            if (null == className)
                throw new IllegalArgumentException("Qualified Class name must be provided");
            if (null != className && className.contains(".class"))
                className = className.replace(".class", "");
            MavenClassLoader loader = getClassLoader(pathMavenHome, pathDependencyPOM, pathDependencyJars);
            Class<?> loadedClass = loader.loadClass(className);
            MethodCallAnalyzer.analyzeAndPrintOnlyLinkedMethodCalls(loadedClass, filterPkgScan, loader, Boolean.TRUE);
        } catch (Exception e) {
            e.printStackTrace();
        }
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
        analyzeAndPrintOnlyLinkedMethodCalls(className, filterPkgScan, null, pathDependencyPOM, pathDependencyJars);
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
        try {
            if (null == className)
                throw new IllegalArgumentException("Qualified Class name must be provided");
            if (null != className && className.contains(".class"))
                className = className.replace(".class", "");
            MavenClassLoader loader = getClassLoader(pathMavenHome, pathDependencyPOM, pathDependencyJars);
            Class<?> loadedClass = loader.loadClass(className);
            MethodCallAnalyzer.analyzeAndPrintAllMethodCalls(loadedClass, filterPackageScan, loader, Boolean.TRUE);
        } catch (Exception e) {
            e.printStackTrace();
        }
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
        analyzeAndPrintAllMethodCalls(className, filterPackageScan, null, pathDependencyPOM, pathDependencyJars);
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
        try {
            if (null == className)
                throw new IllegalArgumentException("Qualified Class name must be provided");
            if (null != className && className.contains(".class"))
                className = className.replace(".class", "");
            MavenClassLoader loader = getClassLoader(pathMavenHome, pathDependencyPOM, pathDependencyJars);
            Class<?> loadedClass = loader.loadClass(className);
            MethodCallAnalyzer.analyzeAndPrintOnlyLinkedMethodCalls(loadedClass, filterPackageScan, loader, Boolean.FALSE);
            return MethodCallAnalyzer.getLinkedClassesAndMethods();
        } catch (Exception e) {
            e.printStackTrace();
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
        try {
            if (null == className)
                throw new IllegalArgumentException("Qualified Class name must be provided");
            if (null != className && className.contains(".class"))
                className = className.replace(".class", "");
            MavenClassLoader loader = getClassLoader(pathMavenHome, pathDependencyPOM, pathDependencyJars);
            Class<?> loadedClass = loader.loadClass(className);
            MethodCallAnalyzer.analyzeAndPrintAllMethodCalls(loadedClass, filterPackageScan, loader, Boolean.FALSE);
            return MethodCallAnalyzer.getAllTraversedClassesAndMethods();
        } catch (Exception e) {
            e.printStackTrace();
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
        try {
            // If pathMavenHome is null, try to find it automatically
            String mavenHome = pathMavenHome;
            if (mavenHome == null) {
                mavenHome = MavenDependencyResolver.findMavenHomePath();
            }
            
            MavenClassLoader loader = new MavenClassLoader(mavenHome, pathDependencyPOM, pathDependencyJars);
            if (null == loader || null == loader.getClassLoader())
                throw new RuntimeException("Failed to dependent jar class loader");
            Thread.currentThread().setContextClassLoader(loader.getClassLoader());
            return loader;
        }catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }
}
