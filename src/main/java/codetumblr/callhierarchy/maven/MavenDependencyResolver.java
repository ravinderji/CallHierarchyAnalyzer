package codetumblr.callhierarchy.maven;


import java.io.BufferedReader;
import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Collections;
import java.util.Scanner;

import org.apache.maven.shared.invoker.DefaultInvocationRequest;
import org.apache.maven.shared.invoker.DefaultInvoker;
import org.apache.maven.shared.invoker.InvocationRequest;
import org.apache.maven.shared.invoker.InvocationResult;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * MavenDependencyResolver is responsible for resolving and downloading Maven dependencies.
 * It uses the Maven Invoker to execute Maven goals and download dependencies specified in a POM file.
 * 
 * This class provides functionality to:
 * - Download Maven dependencies to a specified directory
 * - Check for existing JAR files in a directory
 * - Verify if Maven is installed on the system
 *
 * @author Ravinderjeet Singh Nagpal
 * @version 1.0
 */
public class MavenDependencyResolver {
    private static final Logger logger = LogManager.getLogger(MavenDependencyResolver.class);
    
    private static String cachedMavenHomePath = null;

    /**
     * Downloads Maven dependencies specified in a POM file to a target directory.
     * This method uses the Maven Invoker to execute the dependency:copy-dependencies goal.
     *
     * @param mavenHomePath   The path to the Maven home directory
     * @param pomPath         The path to the POM file containing the dependencies to download
     * @param targetDirectory The directory where the dependencies will be downloaded to
     * @throws Exception If there is an error downloading the dependencies
     */
    public static void downloadMavenDependencies(String mavenHomePath, String pomPath, String targetDirectory) throws Exception{
        File[] existingJarFiles = checkAndResolveExistingJarFiles(mavenHomePath, pomPath, targetDirectory);

        if(existingJarFiles.length == 0 || null != pomPath) {
            try {
                // Step 1: Create an InvocationRequest
                InvocationRequest request = new DefaultInvocationRequest();
                request.setPomFile(new File(pomPath));

                // Step 2: Set the goal to copy dependencies
                request.setGoals(Collections.singletonList("dependency:copy-dependencies"));

                // Step 3: Set local repository and output directory for the copied dependencies
                request.setProperties(System.getProperties());
                request.getProperties().setProperty("outputDirectory", targetDirectory); // Destination for copied dependencies

                // Step 4: Use DefaultInvoker to invoke the request
                DefaultInvoker invoker = new DefaultInvoker();
                // Optionally set Maven home if necessary
                invoker.setMavenHome(new File(mavenHomePath));  // Optional, if Maven is not in PATH
                InvocationResult result = invoker.execute(request);

                // Step 5: Check result for success or failure
                if (result.getExitCode() == 0) {
                    System.out.println("Dependencies resolved and copied successfully to: " + targetDirectory);
                } else {
                    System.err.println("Failed to resolve and copy dependencies. Error code: " + result.getExitCode());
                }

            } catch (Exception e) {
                throw e;
            }
        }else
            throw new RuntimeException("Failed to load for find dependencies/jar");
    }

    /**
     * This function checks if there are existing JAR files in the target directory and
     * resolves Maven dependencies if necessary.
     *
     * @param mavenHomePath The path to the Maven installation directory. If Maven is not installed or not in the PATH,
     *                      this parameter is required.
     * @param pomPath       The path to the POM file of the Maven project.
     * @param targetDirectory The directory where the resolved JAR files will be copied to.
     * @return An array of File objects representing the existing JAR files in the target directory.
     * @throws IllegalArgumentException If the POM path or target directory is null, or if Maven is not installed and
     *                                  the mavenHomePath is null.
     */
    private static File[] checkAndResolveExistingJarFiles(String mavenHomePath, String pomPath, String targetDirectory) {
        File[] jarFiles;

        // Check if the POM path is null
        if (null == pomPath) {
            throw new IllegalArgumentException("Path to the POM file should not be null");
        }

        // Check if the target directory is null
        if (null == targetDirectory) {
            throw new IllegalArgumentException("Target directory should not be null");
        } else {
            // List all JAR files in the target directory
            jarFiles = getJarFiles(targetDirectory);
        }

        // Check if Maven is installed and the mavenHomePath is null
        if (null == mavenHomePath && !isMavenInstalled() && jarFiles.length == 0) {
            throw new IllegalArgumentException("Path to the Maven installation directory");
        }

        return jarFiles;
    }

    /**
     * Gets an array of JAR files in the specified directory.
     * This method filters files to only include those with a .jar extension.
     *
     * @param targetDirectory The directory to search for JAR files
     * @return An array of File objects representing the JAR files in the directory
     */
    public static File[] getJarFiles(String targetDirectory) {
        File[] jarFiles;
        jarFiles = new File(targetDirectory).listFiles(new FileFilter() {
            @Override
            public boolean accept(File pathname) {
                if (pathname.getName().endsWith(".jar")) {
                    return true;
                }
                return false;
            }
        });
        return jarFiles;
    }

    /**
     * Checks if Maven is installed on the system.
     * This method executes the 'mvn -version' command and checks the exit code.
     *
     * @return true if Maven is installed, false otherwise
     */
    public static boolean isMavenInstalled() {
        ProcessBuilder processBuilder = new ProcessBuilder();
        processBuilder.command("mvn", "-version");

        try {
            Process process = processBuilder.start();

            // Capture the output from the command
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            StringBuilder output = new StringBuilder();

            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }

            // Wait for the process to complete
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                System.out.println("Maven Version Output:\n" + output);
                return true; // Maven is installed
            } else {
                System.err.println("Maven command failed with exit code: " + exitCode);
                return false; // Maven is not installed
            }

        } catch (IOException | InterruptedException e) {
            logger.error("Error occurred while checking Maven installation", e);
            return false; // Error occurred while executing the command
        }
    }

    /**
     * Finds the Maven home path automatically using various methods:
     * 1. Check if we have a cached path from previous calls
     * 2. Check M2_HOME environment variable
     * 3. Check MAVEN_HOME environment variable
     * 4. Try to extract path from 'mvn --version' command output
     * 5. Check common installation locations
     * 6. Prompt the user to enter the path if all else fails
     *
     * @return The path to the Maven home directory
     */
    public static String findMavenHomePath() {
        // If we already have a cached path, return it
        if (cachedMavenHomePath != null) {
            return cachedMavenHomePath;
        }
        
        // Check environment variables
        String mavenHome = System.getenv("M2_HOME");
        if (mavenHome != null && !mavenHome.isEmpty() && new File(mavenHome).exists()) {
            cachedMavenHomePath = mavenHome;
            return mavenHome;
        }
        
        mavenHome = System.getenv("MAVEN_HOME");
        if (mavenHome != null && !mavenHome.isEmpty() && new File(mavenHome).exists()) {
            cachedMavenHomePath = mavenHome;
            return mavenHome;
        }
        
        // Try to get Maven path from mvn --version command
        mavenHome = findMavenPathFromCommand();
        if (mavenHome != null) {
            cachedMavenHomePath = mavenHome;
            return mavenHome;
        }
        
        // Check common installation locations
        String[] commonLocations = {
            "/usr/share/maven",
            "/usr/local/maven",
            "/opt/maven",
            System.getProperty("user.home") + "/apache-maven",
            "C:\\Program Files\\Apache\\maven",
            "C:\\maven"
        };
        
        for (String location : commonLocations) {
            File file = new File(location);
            if (file.exists() && file.isDirectory()) {
                cachedMavenHomePath = location;
                return location;
            }
        }
        
        // If all else fails, prompt the user
        mavenHome = promptForMavenHome();
        if (mavenHome != null && !mavenHome.isEmpty()) {
            cachedMavenHomePath = mavenHome;
            return mavenHome;
        }
        
        throw new RuntimeException("Could not find Maven home path. Please set M2_HOME or MAVEN_HOME environment variable.");
    }
    
    /**
     * Attempts to find the Maven home path by parsing the output of 'mvn --version' command.
     *
     * @return The Maven home path if found, null otherwise
     */
    private static String findMavenPathFromCommand() {
        if (!MavenDependencyResolver.isMavenInstalled()) {
            return null;
        }
        
        ProcessBuilder processBuilder = new ProcessBuilder();
        processBuilder.command("mvn", "--version");
        
        try {
            Process process = processBuilder.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            
            while ((line = reader.readLine()) != null) {
                // Look for the line containing Maven home path
                if (line.contains("Maven home:")) {
                    // Extract the path after "Maven home:"
                    String mavenHome = line.substring(line.indexOf("Maven home:") + "Maven home:".length()).trim();
                    if (new File(mavenHome).exists()) {
                        return mavenHome;
                    }
                }
            }
            
            process.waitFor();
            
        } catch (IOException | InterruptedException e) {
            logger.error("Failed to find Maven path from command", e);
        }
        
        return null;
    }
    
    /**
     * Prompts the user to enter the Maven home path.
     *
     * @return The Maven home path entered by the user
     */
    private static String promptForMavenHome() {
        System.out.println("Maven home path could not be detected automatically.");
        System.out.print("Please enter the path to your Maven installation: ");
        
        try (Scanner scanner = new Scanner(System.in)) {
            String mavenHome = scanner.nextLine().trim();
            
            // Validate the path
            File mavenHomeDir = new File(mavenHome);
            if (!mavenHomeDir.exists() || !mavenHomeDir.isDirectory()) {
                System.out.println("The specified path does not exist or is not a directory.");
                return null;
            }
            
            // Check if it looks like a Maven installation (contains bin/mvn or bin/mvn.cmd)
            File mvnExecutable = new File(mavenHome + "/bin/mvn");
            File mvnCmdExecutable = new File(mavenHome + "/bin/mvn.cmd");
            
            if (!mvnExecutable.exists() && !mvnCmdExecutable.exists()) {
                System.out.println("The specified directory does not appear to be a valid Maven installation.");
                System.out.println("It should contain bin/mvn or bin/mvn.cmd executable.");
                return null;
            }
            
            return mavenHome;
        }
    }
}

