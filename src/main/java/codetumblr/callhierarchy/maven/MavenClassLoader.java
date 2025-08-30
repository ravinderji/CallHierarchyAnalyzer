package codetumblr.callhierarchy.maven;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.CodeSource;
import java.security.ProtectionDomain;
import java.util.Arrays;
import java.util.Objects;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * MavenClassLoader is responsible for loading Java classes from JAR files.
 * It can either load JAR files from a specified directory or download them
 * using Maven based on a provided POM file.
 *
 * This class creates a URLClassLoader that can load classes from the JAR files,
 * making them available for analysis by the Call Hierarchy Analyzer.
 *
 * @author Ravinderjeet Singh Nagpal
 * @version 1.0
 */
public class MavenClassLoader {
    private static final Logger logger = LogManager.getLogger(MavenClassLoader.class);
    
    /** The URLClassLoader that loads classes from JAR files */
    private URLClassLoader classLoader;
    
    /** The name of the directory where configuration files are stored */
    private static final String CALL_GRAPH_CONFIG_DIR_NAME = "call_graph_config";
    
    /** The name of the directory where downloaded dependencies are stored */
    private static final String CALL_GRAPH_CONFIG_DEPENDENCY_DIR_NAME = "dependencies";
    
    /** The directory where configuration files are stored */
    public static File CALL_GRAPH_CONFIG_DIR = null;
    
    /** The directory where downloaded dependencies are stored */
    public static File CALL_GRAPH_DEPENDENCIES_DIR = null;

    /**
     * Constructs a new MavenClassLoader that can load classes from JAR files.
     * The JAR files can either be loaded from a specified directory or downloaded
     * using Maven based on a provided POM file.
     *
     * @param pathMavenHome         The path to the Maven home directory
     * @param pathDependencyPomXml  The path to the POM file of the project to analyze
     * @param dependentJarDirPath   The path to the directory containing the JAR files (optional)
     * @throws Exception If there is an error loading the JAR files or creating the class loader
     */
    public MavenClassLoader(String pathMavenHome, String pathDependencyPomXml, String dependentJarDirPath) throws Exception {
        File[] jarFiles = null;
        if (null == dependentJarDirPath && null == pathDependencyPomXml)
            throw new IllegalArgumentException("Either path for dependent Jars or path for dependent pom must be provided");
        else if (null != dependentJarDirPath) {
            File file = new File(dependentJarDirPath);
            if (!file.exists() ||!file.isDirectory()) {
                throw new IOException("Invalid dependency jar directory path: " + file.getPath());
            }
            jarFiles = MavenDependencyResolver.getJarFiles(dependentJarDirPath);
            if (jarFiles.length == 0) {
                System.out.println("Jar files not found... trying to download the jar files from the input pom using maven");
                if (null == pathMavenHome || null == pathDependencyPomXml)
                    throw new IllegalArgumentException("Both path for dependent Jars and path for dependent pom must be provided");
                else {
                    MavenDependencyResolver.downloadMavenDependencies(pathMavenHome, pathDependencyPomXml, dependentJarDirPath);
                    jarFiles = MavenDependencyResolver.getJarFiles(file.getPath());
                }
            }else{
                URL[] urls = Arrays.stream(jarFiles).map(File::toURI).map(uri -> {
                    try {
                        return uri.toURL();
                    } catch (MalformedURLException e) {
                        throw new RuntimeException(e);
                    }
                }).filter(Objects::nonNull).toArray(URL[]::new);
                this.classLoader = new URLClassLoader(urls);
            }
        }else if(null == dependentJarDirPath && null != pathMavenHome && null != pathDependencyPomXml) {
            File file = createConfigDirectory();
            if (!file.exists() || !file.isDirectory()) {
                throw new IOException("Invalid dependency path: " + file.getPath());
            }

            jarFiles = MavenDependencyResolver.getJarFiles(file.getPath());
            if (jarFiles.length == 0) {
                MavenDependencyResolver.downloadMavenDependencies(pathMavenHome, pathDependencyPomXml, file.getPath());
                jarFiles = MavenDependencyResolver.getJarFiles(file.getPath());
            }

            URL[] urls = Arrays.stream(jarFiles).map(File::toURI).map(uri -> {
                try {
                    return uri.toURL();
                } catch (MalformedURLException e) {
                    throw new RuntimeException(e);
                }
            }).filter(Objects::nonNull).toArray(URL[]::new);
            this.classLoader = new URLClassLoader(urls);
            Thread.currentThread().setContextClassLoader(this.classLoader);
        }else{
            throw new IllegalArgumentException("Please check the input parameters to resolve dependent jars files");
        }
    }

    /**
     * Creates a configuration directory for storing downloaded dependencies.
     * The directory is created in the same location as the JAR file containing this class.
     *
     * @return The directory where downloaded dependencies will be stored
     * @throws Exception If there is an error creating the directory
     */
    private File createConfigDirectory() throws Exception {
        String currentDir = new File(MavenClassLoader.class.getProtectionDomain().getCodeSource().getLocation().toURI()).getParent();
        System.out.println("Current Directory: " + currentDir);
        // Create a new folder in the current directory
        File callGraphConfigDir = new File(currentDir, CALL_GRAPH_CONFIG_DIR_NAME);
        File download_directory = null;
        if (!callGraphConfigDir.exists()) {
            boolean created = callGraphConfigDir.mkdir(); // Create the directory
            if (created) {
                System.out.println("Call graph config created successfully at: " + callGraphConfigDir.getAbsolutePath());
                download_directory = new File(callGraphConfigDir.getPath(), CALL_GRAPH_CONFIG_DEPENDENCY_DIR_NAME);
                if (!download_directory.exists()) {
                    boolean download_dir_created = download_directory.mkdir(); // Create the directory
                } else
                    System.out.println("Maven dependency directory already exists ");
            } else
                throw new RuntimeException("Failed to create graph config directory");
        } else {
            System.out.println("CallGraphConfig directory already exists at: " + callGraphConfigDir.getAbsolutePath());
            download_directory = new File(callGraphConfigDir.getPath(), CALL_GRAPH_CONFIG_DEPENDENCY_DIR_NAME);
            if (!download_directory.exists())
                download_directory.mkdir();
        }
        CALL_GRAPH_CONFIG_DIR = callGraphConfigDir;
        CALL_GRAPH_DEPENDENCIES_DIR = download_directory;
        return download_directory;
    }

    /**
     * Loads a class with the specified name using the URLClassLoader.
     *
     * @param className The fully qualified name of the class to load
     * @return The loaded Class object
     * @throws ClassNotFoundException If the class cannot be found
     */
    public Class<?> loadClass(String className) throws ClassNotFoundException {
        return classLoader.loadClass(className);
    }

    /**
     * Closes the URLClassLoader, releasing any resources it holds.
     *
     * @throws IOException If there is an error closing the class loader
     */
    public void close() throws IOException {
        classLoader.close();
    }

    /**
     * Gets the path to the JAR file containing the specified class.
     *
     * @param clazz The class to find the path for
     * @return The path to the JAR file containing the class
     * @throws Exception If there is an error finding the path
     */
    public String getPath(Class<?> clazz) throws Exception {
        String path = "";
        ProtectionDomain protectionDomain = clazz.getProtectionDomain();

        // Get the CodeSource associated with the ProtectionDomain
        CodeSource codeSource = protectionDomain.getCodeSource();

        if (codeSource != null) {
            // Get the location (URL) from the CodeSource
            URL location = codeSource.getLocation();
            System.out.println("The class was loaded from: " + location);

            // Convert the URL to a path (if needed)
            path = location.getPath();
            System.out.println("Path: " + path);
            System.out.println("File: " + location.toURI());
        } else {
            System.out.println("CodeSource is null, unable to determine the class location.");
        }
        return path;
    }

    /**
     * Gets the URLClassLoader used by this MavenClassLoader.
     *
     * @return The URLClassLoader
     */
    public ClassLoader getClassLoader() {
        return this.classLoader;
    }

//    public static void main(String[] args) {
//        String className = "codetumblr.poc.monolith.MonolithEntryPoint"; // Fully qualified class name
//
//        try {
//            MavenClassLoader loader = new MavenClassLoader();
//            Class<?> loadedClass = loader.loadClass(className);
//            getPath(loadedClass);
//            Object instance = loadedClass.getDeclaredConstructor().newInstance();
//            System.out.println("Loaded class: " + loadedClass.getName());
//            System.out.println("Instance created: " + instance);
//            loader.close();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
}

