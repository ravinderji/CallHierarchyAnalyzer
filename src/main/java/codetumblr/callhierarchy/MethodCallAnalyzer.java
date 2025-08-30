package codetumblr.callhierarchy;

import codetumblr.callhierarchy.maven.MavenClassLoader;
import com.google.common.base.Strings;
import org.apache.bcel.Repository;
import org.apache.bcel.classfile.ClassParser;
import org.apache.bcel.classfile.JavaClass;
import org.apache.bcel.classfile.Method;
import org.apache.bcel.generic.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.*;

/**
 * MethodCallAnalyzer is the core class responsible for analyzing Java bytecode to identify method call hierarchies.
 * It uses the Apache BCEL (Byte Code Engineering Library) to parse and analyze Java class files,
 * extracting method call information and building a call graph.
 *
 * The class provides functionality to:
 * - Analyze method calls within a Java class
 * - Filter method calls based on package names
 * - Generate a call graph showing the hierarchy of method calls
 * - Differentiate between linked and all method calls
 *
 * @author Ravinderjeet Singh Nagpal
 * @version 1.0
 */
public class MethodCallAnalyzer {
    private static final Logger logger = LogManager.getLogger(MethodCallAnalyzer.class);
    
    /**
     * Map to store only the methods of linked classes that are directly called from the input source class methods.
     * This map represents the focused call hierarchy that is directly connected to the source class.
     */
    private static final Map<String, Record> records = new LinkedHashMap<>();

    /**
     * Map to store all methods of linked classes, whether they are directly called from the input source class or not.
     * This map represents the complete call hierarchy, including methods that may not be directly linked to the source class.
     */
    private static final Map<String, Record> visitedRecords = new HashMap<>();


    /**
     * Analyzes and print the call hierarchy of a given Java class within a specified zip/jar file, identifies method calls, and generates a call graph of only directly linked methods (non-transitive) to source/main class.
     * Level 0 denotes main entry class and all its methods which includes the calls specific to the given source/main input class @param clazz and its methods and only linked classes and their methods in the hierarchy, containing level 1, 2 , etc.
     * Level 1, 2 , 3 ... and so on , etc.; includes the calls hierarchy to the nested linked classes and all methods whether these methods linked to the methods of the source/main class only.

     * @param loadedClass    The loaded class object of the source/main input Java class to analyze.
     * @param filterPackage The package name to filter method calls. Only method calls within this package will be analyzed.
     * @param classLoader   The class loader to load the Java class.
     */
    public static void analyzeAndPrintOnlyLinkedMethodCalls(Class<?> loadedClass, String[] filterPackage, MavenClassLoader classLoader, Boolean printHierarchy) throws Exception {
        //  zipJarPath    The path to the zip/jar file containing the Java class.
        String zipJarPath = classLoader.getPath(loadedClass);
        logger.info(zipJarPath);
        // clazz         The fully qualified name of the source/main input Java class to analyze.
        String clazz = loadedClass.getCanonicalName().replace(".", "/") + ".class";
        MethodCallAnalyzer analyzer = new MethodCallAnalyzer();
        analyzer.analyzeMethodCalls(zipJarPath, clazz, filterPackage, classLoader.getClassLoader());
        if(printHierarchy) {
            logger.info("====================START============================");
            records.values().stream().sorted(Comparator.comparingInt(Record::getLevel)).forEach(record -> {
                logger.info("\nCaller:");
                logger.info("|--L" + record.getLevel() + " --> " + record);
                recursivePrint(record.getCalledRecords());
            });
            logger.info("====================END============================");
        }
    }

    /**
     * Analyzes and print the call hierarchy of a given Java class within a specified zip/jar file, identifies method calls, and generates a call graph of all methods (linked or non-linked i.e. transitive as well) to source/main class.
     * Level 0 denotes main entry class and all its methods which includes the calls specific to the given source input class @param clazz and its methods and linked classes and their methods in the hierarchy, containing level 1, 2 , etc.
     * Level 1, 2 , 3 ... and so on , etc.; includes the calls hierarchy to the nested linked classes and all methods whether these methods may or may not link to the methods of the main class.

     * @param loadedClass    The loaded class object of the source/main input Java class to analyze.
     * @param filterPackage The package name to filter method calls. Only method calls within this package will be analyzed.
     * @param classLoader   The class loader to load the Java class.
     */
    public static void analyzeAndPrintAllMethodCalls(Class<?> loadedClass, String[] filterPackage, MavenClassLoader classLoader, Boolean printHierarchy) throws Exception {
        //  zipJarPath    The path to the zip/jar file containing the Java class.
        String zipJarPath = classLoader.getPath(loadedClass);
        logger.info(zipJarPath);
        // clazz         The fully qualified name of the source/main input Java class to analyze.
        String clazz = loadedClass.getCanonicalName().replace(".", "/") + ".class";
        MethodCallAnalyzer analyzer = new MethodCallAnalyzer();
        analyzer.analyzeMethodCalls(zipJarPath, clazz, filterPackage, classLoader.getClassLoader());
        if(printHierarchy) {
            logger.info("====================START============================");
            visitedRecords.values().stream().sorted(Comparator.comparingInt(Record::getLevel)).forEach(record -> {
                logger.info("\nCaller:");
                logger.info("|--L" + record.getLevel() + " --> " + record);
                recursivePrint(record.getCalledRecords());
            });
            logger.info("====================END============================");
        }
    }


    /**
     * Recursively prints the call hierarchy of the given set of {@link Record} objects.

     * @param records The set of {@link Record} objects representing the call graph.
     * The function checks if the set of records is not empty. If it's not, it iterates over each record and prints its level, signature, and the called records.
     * It then recursively calls itself to print the nested called records.
     * If the set of records is empty, the function returns without any further action.
     */
    private static void recursivePrint(Set<Record> records) {
        if (!records.isEmpty()) {
            records.forEach(call ->
            {
                logger.info("{}|--L{} ---> {}", Strings.repeat("\t", call.getLevel()), call.getLevel(), call);
                recursivePrint(call.getCalledRecords());
            });
            logger.info("");
        }
    }


    /**
     * Analyzes the method calls within a specified Java class located in a zip/jar file.

     * @param zipJarFile    The path to the zip/jar file containing the Java class.
     * @param classFilePath The file path of the Java class within the zip/jar file.
     * @param filterPackage The package name to filter method calls. Only method calls within this package will be analyzed.
     * @param classLoader   The class loader to load the Java class.

     * This function loads the specified Java class from the zip/jar file, traverses all its methods, and analyzes the method calls.
     * It uses the provided filter package to determine which method calls to analyze.
     * If an IOException occurs during the analysis, it will be caught and the exception's stack trace will be printed.
     */
    private void analyzeMethodCalls(String zipJarFile, String classFilePath, String[] filterPackage, ClassLoader classLoader) {
        try {
            // Load the class file from the zip/jar file
            ClassParser parser = new ClassParser(zipJarFile, classFilePath);
            JavaClass javaClass = parser.parse();
            // Traverse all methods
            traverseMethods(filterPackage, classLoader, javaClass);
        } catch (IOException e) {
            logger.error("Error analyzing method calls", e);
        }
    }

    /**
     * Traverses all methods within the specified Java class and analyzes each method call.
     *
     * @param filterPackage The package name to filter method calls. Only method calls within this package will be analyzed.
     * @param classLoader   The class loader to load the Java class.
     * @param javaClass     The Java class to analyze.

     * This function iterates over all methods in the given Java class and calls the {@link #analyzeMethod} function for each method.
     * The function uses the provided filter package to determine which method calls to analyze.
     */
    private void traverseMethods(String[] filterPackage, ClassLoader classLoader, JavaClass javaClass) {
        // Traverse all methods
        for (Method method : javaClass.getMethods()) {
            analyzeMethod(javaClass, method, filterPackage, classLoader, null);
        }
    }

    /**
     * Traverses a specific method within the Java class and analyzes its calls.
     * This method is used for recursive analysis of method calls.
     *
     * @param filterPackage  The package names to filter method calls
     * @param classLoader    The class loader to load the Java class
     * @param javaClass      The Java class containing the method
     * @param method         The specific method to analyze
     * @param optionalRecord The optional parent record in the call hierarchy
     */
    private void traverseMethod(String[] filterPackage, ClassLoader classLoader, JavaClass javaClass, Method method, Optional<Record> optionalRecord) {
        analyzeMethod(javaClass, method, filterPackage, classLoader, optionalRecord.orElse(null));
    }

    /**
     * Analyzes a method to find which methods it calls.
     * This is the core method that examines the bytecode instructions to identify method invocations.
     *
     * @param javaClass    The Java class containing the method
     * @param method       The method to analyze
     * @param filterPkg    The package names to filter method calls
     * @param classLoader  The class loader to load the Java class
     * @param parentRecord The parent record in the call hierarchy (null for top-level methods)
     */
    private void analyzeMethod(JavaClass javaClass, Method method, String[] filterPkg, ClassLoader classLoader, Record parentRecord) {
        Record calleeRecord;
        int level = parentRecord == null ? 0 : parentRecord.getLevel();
        ClassGen classGen = new ClassGen(javaClass);
        MethodGen methodGen = new MethodGen(method, javaClass.getClassName(), classGen.getConstantPool());
        String calleeClassMethodSignature = classGen.getClassName() + "." + methodGen.getName() + "(" + getArgumentTypesString(methodGen.getArgumentTypes(), filterPkg) + ")";

        InstructionList instructionList = methodGen.getInstructionList();
        if (signatureMatchScanPkgFilter(calleeClassMethodSignature,filterPkg) && instructionList != null) {

            if (!visitedRecords.containsKey(calleeClassMethodSignature)) {
                if (null != parentRecord && parentRecord.getSignature().equals(calleeClassMethodSignature))
                    calleeRecord = parentRecord;
                else
                    calleeRecord = new Record(classGen.getClassName(), methodGen.getName(), getArgumentTypesString(methodGen.getArgumentTypes(), filterPkg), level);
                visitedRecords.put(calleeClassMethodSignature, calleeRecord);
                if (level == 0)
                    records.put(calleeClassMethodSignature, calleeRecord);
            } else
                calleeRecord = visitedRecords.get(calleeClassMethodSignature);


            // Increase the level of the record
            for (InstructionHandle handle : instructionList.getInstructionHandles()) {
                Instruction instruction = handle.getInstruction();

                // Check if the instruction is a method invocation
                if (instruction instanceof InvokeInstruction) {
                    InvokeInstruction invokeInstruction = (InvokeInstruction) instruction;

                    // Get the class name, method name, and method signature (with argument types)
                    String calledClassName = invokeInstruction.getReferenceType(methodGen.getConstantPool()).toString();
                    String calledMethodName = invokeInstruction.getMethodName(methodGen.getConstantPool());

                    // Get the argument types for the called method, including handling of generics
                    Type[] argumentTypes = invokeInstruction.getArgumentTypes(methodGen.getConstantPool());
                    String argumentTypesStr = getArgumentTypesString(argumentTypes, filterPkg);

                    // Build the fully qualified method signature with argument types
                    String calledClassMethodSignature = calledClassName + "." + calledMethodName + "(" + argumentTypesStr + ")";

                    // Filter to only include classes containing "com.xyz"
                    if (signatureMatchScanPkgFilter(calledClassMethodSignature,filterPkg)) {
                        Set<Record> calledRecords = calleeRecord.getCalledRecords();
                        Record calledRecord = new Record(calledClassName, calledMethodName, argumentTypesStr, calleeRecord.getLevel() + 1);
                        if (!calledRecords.contains(calledRecord)) {
                            calledRecords.add(calledRecord);
                            analyzeCalledMethod(calledRecord, filterPkg, classLoader);
                        }
                    }
                }
            }
        }
    }

    /**
     * Recursively analyzes the called method to find further invocations.
     * This method loads the called class and continues the analysis process for the called method.
     *
     * @param record      The record representing the called method
     * @param filterPkg   The package names to filter method calls
     * @param classLoader The class loader to load the Java class
     */
    private void analyzeCalledMethod(Record record, String[] filterPkg, ClassLoader classLoader) {
        try {
            if (null != classLoader) {
                org.apache.bcel.util.Repository repository = new org.apache.bcel.util.ClassLoaderRepository(classLoader);
                Repository.setRepository(repository);
            }
            // Load the called class
            JavaClass callerClass = Repository.lookupClass(record.getCallerClass());
            if (callerClass != null) {
                ClassGen classGen = new ClassGen(callerClass);

                Method method = null;
                for (Method currMethod : callerClass.getMethods()) {
                    MethodGen methodGen = new MethodGen(currMethod, callerClass.getClassName(), classGen.getConstantPool());
                    String signature = classGen.getClassName() + "." + methodGen.getName() + "(" + getArgumentTypesString(methodGen.getArgumentTypes(), filterPkg) + ")";
                    if (signature.equals(record.getSignature())) {
                        method = currMethod;
                        break;
                    }
                }
                if (method != null)
                    traverseMethod(filterPkg, classLoader, callerClass, method, Optional.of(record));
                else
                    logger.warn("Method Not found :: " + record.getCallerMethod());
            } else
                logger.warn("Class Not found :: " + record.getCallerClass());
        } catch (ClassNotFoundException e) {
            logger.error("Error analyzing called method", e);
        }
    }

    /**
     * Helper method to convert the argument types into a readable string, including handling of generics.
     * This method formats the method argument types for display in the call hierarchy.
     *
     * @param argumentTypes The array of argument types
     * @param filterPkg     The package names to filter method calls
     * @return A formatted string representation of the argument types
     */
    private String getArgumentTypesString(Type[] argumentTypes, String[] filterPkg) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < argumentTypes.length; i++) {
            Type type = argumentTypes[i];

            // Handle generic types such as List<com.xyz.CustomClass>
            if (type.toString().contains("<")) {
                String genericType = handleGenericType(type, filterPkg);
                //sb.append(genericType);
            }
            sb.append(type.toString());
            if (i < argumentTypes.length - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    /**
     * Enhanced method to handle all common generics and nested types.
     * This method provides special handling for generic types like List, Set, Map, etc.
     *
     * @param type      The type to handle
     * @param filterPkg The package names to filter method calls
     * @return A formatted string representation of the generic type
     */
    private String handleGenericType(Type type, String[] filterPkg) {
        // For simplicity, we handle some common generic types like List, Set, Map, Queue, etc.
        // You can extend this logic to include other collection types as needed

        if (type.toString().contains("List")) {
            return "List<" + extractGenericType(type, filterPkg) + ">";
        } else if (type.toString().contains("Set")) {
            return "Set<" + extractGenericType(type, filterPkg) + ">";
        } else if (type.toString().contains("Map")) {
            return "Map<" + extractGenericType(type, filterPkg) + ", " + extractGenericType(type, filterPkg) + ">";
        } else if (type.toString().contains("Queue")) {
            return "Queue<" + extractGenericType(type, filterPkg) + ">";
        } else if (type.toString().contains("Optional")) {
            return "Optional<" + extractGenericType(type, filterPkg) + ">";
        }
        return type.toString(); // Return the raw type if no specific generic type is identified
    }

    /**
     * Extracts the generic type from a parameterized type.
     * This method parses the type string to extract the generic parameter type.
     *
     * @param type      The parameterized type
     * @param filterPkg The package names to filter method calls
     * @return The extracted generic type as a string
     */
    private String extractGenericType(Type type, String[] filterPkg) {
        String typeStr = type.toString();
        String customClassName = "";
        // Find any custom class inside the generic structure
        if (typeStr.contains("<") && typeStr.contains(">")) {
            String genericContent = typeStr.substring(typeStr.indexOf("<") + 1, typeStr.lastIndexOf(">"));
            if (signatureMatchScanPkgFilter(genericContent,filterPkg)) {
                customClassName = genericContent; // Use the custom class name found inside the generics
            }
        }

        return customClassName;
    }

    /**
     * Checks if two arrays of argument types match.
     * This method is used to compare method signatures during method lookup.
     *
     * @param methodArgTypes The argument types of the method
     * @param calledArgTypes The argument types of the called method
     * @return true if the argument types match, false otherwise
     */
    private boolean matchArgumentTypes(Type[] methodArgTypes, Type[] calledArgTypes) {
        if (methodArgTypes.length != calledArgTypes.length) {
            return false;
        }
        for (int i = 0; i < methodArgTypes.length; i++) {
            if (!methodArgTypes[i].equals(calledArgTypes[i])) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns the map of linked classes and methods.
     * This map contains only the methods that are directly linked to the source class.
     *
     * @return A map of class/method signatures to Record objects containing call hierarchy information
     */
    public static Map<String, Record> getLinkedClassesAndMethods(){
        return records;
    }

    /**
     * Returns the map of all traversed classes and methods.
     * This map contains all methods that were traversed during the analysis, whether they are directly linked to the source class or not.
     *
     * @return A map of class/method signatures to Record objects containing call hierarchy information
     */
    public static Map<String, Record> getAllTraversedClassesAndMethods(){
        return visitedRecords;
    }

    /**
     * Checks if a method signature matches any of the package filters.
     * This method is used to filter method calls based on package names.
     *
     * @param signature      The method signature to check
     * @param scanPkgFilter  The package filters to match against
     * @return true if the signature matches any of the package filters, false otherwise
     */
    public boolean signatureMatchScanPkgFilter(String signature, String... scanPkgFilter) {
        return Arrays.stream(scanPkgFilter).anyMatch(signature::contains);
    }

    /**
     * Exports call hierarchy to Excel file
     */
    public static void exportToExcel(String fileName, boolean useLinkedOnly) {
        logger.debug("Starting Excel export with fileName: {}, useLinkedOnly: {}", fileName, useLinkedOnly);
        
        try (Workbook workbook = new XSSFWorkbook()) {
            logger.debug("Created Excel workbook");
            Sheet sheet = workbook.createSheet("Call Hierarchy");
            logger.debug("Created worksheet: Call Hierarchy");
            
            // Create header row
            logger.debug("Creating header row");
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Level");
            headerRow.createCell(1).setCellValue("Class Name");
            headerRow.createCell(2).setCellValue("Method Name");
            headerRow.createCell(3).setCellValue("Full Signature");
            headerRow.createCell(4).setCellValue("Next Immediate Linked Class");
            headerRow.createCell(5).setCellValue("Hierarchy");
            logger.debug("Header row created with 6 columns");
            
            int rowNum = 1;
            Map<String, Record> dataMap = useLinkedOnly ? records : visitedRecords;
            logger.debug("Using data map: {} with {} records", 
                useLinkedOnly ? "linked records" : "all visited records", dataMap.size());
            
            // Write all records sorted by level
            Record[] sortedRecords = dataMap.values().stream()
                .sorted(Comparator.comparingInt(Record::getLevel))
                .toArray(Record[]::new);
            logger.debug("Sorted {} records by level for Excel export", sortedRecords.length);
            
            for (Record record : sortedRecords) {
                logger.debug("Processing record: {} at level {}", record.getSignature(), record.getLevel());
                
                String indent = Strings.repeat("\t", record.getLevel());
                String nextLinkedClasses = record.getCalledRecords().stream()
                    .map(Record::getCallerClass)
                    .distinct()
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("");
                
                logger.debug("Next linked classes for {}: {}", record.getSignature(), nextLinkedClasses);
                
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(record.getLevel());
                row.createCell(1).setCellValue(record.getCallerClass());
                row.createCell(2).setCellValue(record.getCallerMethod());
                row.createCell(3).setCellValue(record.getSignature());
                row.createCell(4).setCellValue(nextLinkedClasses);
                row.createCell(5).setCellValue(indent + "|--L" + record.getLevel() + " --> " + record.getSignature());
                
                logger.debug("Added row {} for record: {}", rowNum - 1, record.getSignature());
            }
            
            logger.debug("Auto-sizing columns");
            // Auto-size columns
            for (int i = 0; i < 6; i++) {
                sheet.autoSizeColumn(i);
            }
            logger.debug("Column auto-sizing completed");
            
            logger.debug("Writing Excel file to: {}", fileName);
            try (FileOutputStream fileOut = new FileOutputStream(fileName)) {
                workbook.write(fileOut);
                logger.info("Excel file created successfully: {}", fileName);
                logger.debug("Excel file size: {} bytes", new java.io.File(fileName).length());
            }
        } catch (IOException e) {
            logger.error("Error creating Excel file {}: {}", fileName, e.getMessage());
            logger.debug("Excel creation exception details:", e);
        }
    }
}

