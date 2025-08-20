package codetumblr.poc.callhierarchy;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * The Record class represents a node in the method call hierarchy graph.
 * Each Record instance contains information about a method call, including
 * the caller class, caller method, arguments, and the level in the call hierarchy.
 * It also maintains a set of Record objects representing methods called by this method.
 *
 * This class is used by the MethodCallAnalyzer to build and represent the call graph.
 *
 * @author Ravinderjeet Singh Nagpal
 * @version 1.0
 */
public class Record {
    /** The fully qualified name of the class containing the method */
    private String callerClass;
    
    /** The name of the method */
    private String callerMethod;
    
    /** The string representation of the method arguments */
    private String arguments;
    
    /** The level in the call hierarchy (0 for entry points, increasing for nested calls) */
    private int level;
    
    /** The fully qualified signature of the method, including class name, method name, and arguments */
    private String classMethodSignature;
    
    /** The set of methods called by this method, represented as Record objects */
    private Set<Record> calledRecords = new LinkedHashSet<>();

    /**
     * Constructs a new Record object representing a method in the call hierarchy.
     *
     * @param callerClass  The fully qualified name of the class containing the method
     * @param callerMethod The name of the method
     * @param argument     The string representation of the method arguments
     * @param level        The level in the call hierarchy (0 for entry points, increasing for nested calls)
     */
    public Record(String callerClass, String callerMethod, String argument, int level)
    {
        this.callerClass = callerClass;
        this.callerMethod = callerMethod;
        this.arguments = argument;
        this.classMethodSignature = callerClass + "." + callerMethod + "(" + arguments + ")";
        this.level = level;
    }

    /**
     * Adds a called method to this method's set of called methods.
     *
     * @param calledRecord The Record object representing the called method
     */
    public void addCalledRecord(Record calledRecord) {
        calledRecords.add(calledRecord);
    }

    /**
     * Returns a string representation of this Record, which is the fully qualified method signature.
     *
     * @return The fully qualified method signature
     */
    @Override
    public String toString(){
        return classMethodSignature;
    }

    /**
     * Returns the fully qualified signature of the method.
     *
     * @return The fully qualified method signature
     */
    public String getSignature(){
        return classMethodSignature;
    }
    /**
     * Returns the set of methods called by this method.
     *
     * @return The set of Record objects representing methods called by this method
     */
    public Set<Record> getCalledRecords(){
        return calledRecords;
    }

    /**
     * Compares this Record with another object for equality.
     * Two Record objects are considered equal if they have the same method signature.
     *
     * @param obj The object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        return classMethodSignature.equals(((Record)obj).classMethodSignature);
    }

    /**
     * Returns a hash code value for this Record.
     * The hash code is based on the method signature.
     *
     * @return The hash code value
     */
    @Override
    public int hashCode() {
        return classMethodSignature.hashCode() * 30;
    }

    /**
     * Returns the level of this method in the call hierarchy.
     *
     * @return The level in the call hierarchy (0 for entry points, increasing for nested calls)
     */
    public int getLevel() {
        return level;
    }

    /**
     * Returns the fully qualified name of the class containing this method.
     *
     * @return The fully qualified class name
     */
    public String getCallerClass(){
        return callerClass;
    }

    /**
     * Returns the name of this method.
     *
     * @return The method name
     */
    public String getCallerMethod(){
        return callerMethod;
    }

    /**
     * Returns the string representation of this method's arguments.
     *
     * @return The method arguments as a string
     */
    public String getArguments(){
        return arguments;
    }
}
