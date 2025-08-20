package codetumblr.poc.callhierarchy;

import org.apache.bcel.Repository;
import org.apache.bcel.classfile.ClassParser;
import org.apache.bcel.classfile.JavaClass;
import org.apache.bcel.classfile.Method;
import org.apache.bcel.generic.*;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class MethodCallAnalyzerOld {
    // Map to store each method and the list of methods it calls
    private Map<String, Set<String>> methodCallMap = new LinkedHashMap<>();

    public static void analyze(String clazz, String filterPackage, ClassLoader classLoader) {
        // Example usage: specify the input class file
        // String inputClassFile = "path/to/YourClass.class";
        MethodCallAnalyzerOld analyzer = new MethodCallAnalyzerOld();
        Map<String, Set<String>> methodCalls = analyzer.analyzeMethodCalls(clazz, filterPackage, classLoader);

        // Print the method call map
        methodCalls.forEach((method, calls) -> {
            System.out.println("Method: " + method);
            calls.forEach(call -> System.out.println("  -> Calls: " + call));
        });
    }

    public static void analyze(String zipJarFile, String clazz, String filterPackage, ClassLoader classLoader) {
        // Example usage: specify the input class file
        // String inputClassFile = "path/to/YourClass.class";
        MethodCallAnalyzerOld analyzer = new MethodCallAnalyzerOld();
        Map<String, Set<String>> methodCalls = analyzer.analyzeMethodCalls(zipJarFile, clazz, filterPackage, classLoader);

        // Print the method call map
        methodCalls.forEach((method, calls) -> {
            System.out.println("Method: " + method);
            calls.forEach(call -> System.out.println("  -> Calls: " + call));
        });
    }

    public static void analyze(InputStream clazz, String fileName, String filterPackage, ClassLoader classLoader) throws IOException {
        // Example usage: specify the input class file
        // String inputClassFile = "path/to/YourClass.class";
        MethodCallAnalyzerOld analyzer = new MethodCallAnalyzerOld();
        Map<String, Set<String>> methodCalls = analyzer.analyzeMethodCalls(clazz, fileName, filterPackage, classLoader);

        // Print the method call map
        methodCalls.forEach((method, calls) -> {
            System.out.println("Method: " + method);
            calls.forEach(call -> System.out.println("  -> Calls: " + call));
        });
    }

    public Map<String, Set<String>> analyzeMethodCalls(String zipJarFile, String classFilePath, String filterPackage, ClassLoader classLoader) {
        try {

            // Load the class file from the zip/jar file
            ClassParser parser = new ClassParser(zipJarFile, classFilePath);
            JavaClass javaClass = parser.parse();

            // Traverse all methods
            traverseMethods(filterPackage, classLoader, javaClass);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return methodCallMap;
    }

    // Analyzes method calls in the given class and returns the map of methods and their invocations
    public Map<String, Set<String>> analyzeMethodCalls(String classFilePath, String filterPackage, ClassLoader classLoader) {
        try {

            // Load the class file
            ClassParser parser = new ClassParser(classFilePath);
            JavaClass javaClass = parser.parse();

            // Traverse all methods
            traverseMethods(filterPackage, classLoader, javaClass);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return methodCallMap;
    }

    public Map<String, Set<String>> analyzeMethodCalls(InputStream entryClassInputStream, String fileName, String filterPackage, ClassLoader classLoader) throws IOException {
        try {
            // Load the class file
            ClassParser parser = new ClassParser(entryClassInputStream, fileName);
            JavaClass javaClass = parser.parse();
            traverseMethods(filterPackage, classLoader, javaClass);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return methodCallMap;
    }

    private void traverseMethods(String filterPackage, ClassLoader classLoader, JavaClass javaClass) {
        // Traverse all methods
        for (Method method : javaClass.getMethods()) {
            // Analyze each method for its calls
            analyzeMethod(javaClass, method, filterPackage, classLoader);
        }
    }

    // Analyze a method and find which methods it calls
    private void analyzeMethod(JavaClass javaClass, Method method, String filterPkg, ClassLoader classLoader) {
        ClassGen classGen = new ClassGen(javaClass);
        MethodGen methodGen = new MethodGen(method, javaClass.getClassName(), classGen.getConstantPool());
        InstructionList instructionList = methodGen.getInstructionList();
        String calleeClassMethodSignature = classGen.getClassName() + "." + methodGen.getName() + "(" + getArgumentTypesString(methodGen.getArgumentTypes(), filterPkg) + ")";
        if (!methodCallMap.containsKey(calleeClassMethodSignature) && calleeClassMethodSignature.contains(filterPkg)) {
            methodCallMap.put(calleeClassMethodSignature, new HashSet<>());
        }
        if (calleeClassMethodSignature.contains(filterPkg) && instructionList != null) {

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
                    if (null == filterPkg || calledClassMethodSignature.contains(filterPkg)) {
                        Set<String> calledMethodMap = methodCallMap.get(calleeClassMethodSignature);
                        if (calledMethodMap.isEmpty() || !calledMethodMap.contains(calledClassMethodSignature)) {
                            calledMethodMap.add(calledClassMethodSignature);
                            analyzeCalledMethod(calledClassName, calledMethodName, argumentTypes, filterPkg, classLoader);
                        } else
                            continue;
                    }
                }
            }
        }
    }

    // Recursively analyze the called method to find further invocations
    private void analyzeCalledMethod(String className, String methodName, Type[] argumentTypes, String filterPkg, ClassLoader classLoader) {
        try {
            if (null != classLoader) {
                org.apache.bcel.util.Repository repository = new org.apache.bcel.util.ClassLoaderRepository(classLoader);
                Repository.setRepository(repository);
            }
            // Load the called class
            JavaClass calledClass = Repository.lookupClass(className);
            if (calledClass != null) {
                traverseMethods(filterPkg, classLoader, calledClass);
            }else
                System.out.println("Class Not found :: " + className);
//            if (calledClass != null) {
//                // Find the method in the called class
//                for (Method method : calledClass.getMethods()) {
//                    if (method.getName().equals(methodName) && matchArgumentTypes(method.getArgumentTypes(), argumentTypes)) {
//                        // Recursively analyze the called method for further invocations
//                        analyzeMethod(calledClass, method, filterPkg, classLoader);
//                        break; // Exit once the method is found and analyzed
//                    }
//                }
//            }
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    // Helper method to convert the argument types into a readable string, including handling of generics
    private String getArgumentTypesString(Type[] argumentTypes, String filterPkg) {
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

    // Enhanced method to handle all common generics and nested types
    private String handleGenericType(Type type, String filterPkg) {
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

    // Helper method to extract the generic type (e.g., com.xyz.CustomClass) from a collection type
    private String extractGenericType(Type type, String filterPkg) {
        // For now, let's assume the generic type is a custom class from "com.xyz" package
        // This can be enhanced by more thorough parsing based on type signature, etc.

        // Example: If the generic contains a custom class, e.g., List<com.xyz.SomeClass>
        String typeStr = type.toString();
        String customClassName = "";
        // Find any custom class inside the generic structure
        if (typeStr.contains("<") && typeStr.contains(">")) {
            String genericContent = typeStr.substring(typeStr.indexOf("<") + 1, typeStr.lastIndexOf(">"));
            if (genericContent.contains(filterPkg)) {
                customClassName = genericContent; // Use the custom class name found inside the generics
            }
        }

        return customClassName;
    }

    // Helper method to match argument types when comparing method signatures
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
}

