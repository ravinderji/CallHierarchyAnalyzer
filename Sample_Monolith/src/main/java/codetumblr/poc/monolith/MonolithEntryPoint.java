package codetumblr.poc.monolith;

import java.util.List;
import java.util.Map;

public class MonolithEntryPoint {
    public static void main() {
        // Interface-based class
        Service service = new ServiceImpl();
        service.process("SampleData");
        System.out.println(service.getInfo());

        // ComplexServiceImpl handling
        ComplexServiceImpl complexService = new ComplexServiceImpl();
        complexService.process("ComplexData");
        complexService.handleWithDependency("ComplexData");

        // Recursive method call
        RecursiveClass recursiveClass = new RecursiveClass();
        recursiveClass.recursiveMethod(5);
        recursiveClass.chainMethod();

        // Static method call
        UtilityClass.staticMethod();
        UtilityClass.staticMethodWithDependency(new HelperClass());

        // Advanced data handling with generics
        AdvancedDataHandler advancedHandler = new AdvancedDataHandler();
        advancedHandler.specialDataHandling();

        // Multi-service class usage
        MultiServiceImpl multiService = new MultiServiceImpl();
        multiService.multiCall();
    }
}


// Define an interface
interface Service {
    void process(String data);

    String getInfo();
}

class CustomData{
    String someData;

    public CustomData(String data) {
        this.someData = data;
    }

    public String getSomeData() {
        return someData;
    }

    public void setSomeData(String someData) {
        this.someData = someData;
    }

    @Override
    public String toString() {
        return someData;
    }
}

// Define another interface with generics
interface DataHandler<T> {
    T handle(T data);
}

// Abstract class implementing the first interface
abstract class AbstractService implements Service {

    public void process(String data) {
        System.out.println("AbstractService: Processing data: " + data);
        extendedProcess(data);
    }

    // Abstract method to be implemented by concrete classes
    public abstract void extendedProcess(String data);
}

// Another abstract class implementing DataHandler interface with generics
abstract class AbstractDataHandler<T> implements DataHandler<T> {

    public T handle(T data) {
        System.out.println("AbstractDataHandler: Handling data: " + data);
        return data;
    }

    // Abstract method
    public abstract T handleMore(T data);
}

// Concrete class implementing Service and extending AbstractService
class ServiceImpl extends AbstractService {
    private final DependencyClass dependencyClass = new DependencyClass();

    @Override
    public void extendedProcess(String data) {
        System.out.println("ServiceImpl: Extended processing of: " + data);
        dependencyClass.dependentMethod(data);  // Tightly coupled call
    }


    public String getInfo() {
        return "ServiceImpl Info";
    }

    // Concrete method
    public void performTask() {
        System.out.println("ServiceImpl: Performing task...");
        extendedProcess("TaskData");
    }
}

// Another concrete class implementing an interface and extending abstract class
class ComplexServiceImpl extends AbstractDataHandler<List<CustomData>> implements Service {
    private final HelperClass helperClass = new HelperClass();


    public void process(CustomData data) {
        System.out.println("ComplexServiceImpl: Processing data: " + data);
        helperClass.helperMethod(data.getSomeData());  // Helper class method call
    }


    public void process(String data) {
        System.out.println("ComplexServiceImpl: Processing in multi-service: " + data);
        process(new CustomData(data));
    }

    public String getInfo() {
        return "ComplexServiceImpl Info";
    }

    @Override
    public List<CustomData> handleMore(List<CustomData> data) {
        System.out.println("ComplexServiceImpl: Handling more data.");
        return data;
    }

    public void handleWithDependency(String data) {
        System.out.println("ComplexServiceImpl: Handling with Dependency");
        helperClass.complexHelperMethod(data);  // Calling helper class
    }
}

// Another concrete class with method chain and recursion
class RecursiveClass {
    public void recursiveMethod(int counter) {
        if (counter > 0) {
            System.out.println("RecursiveClass: Counter = " + counter);
            recursiveMethod(counter - 1);  // Recursive call
        }
    }

    public void chainMethod() {
        System.out.println("RecursiveClass: Chain method call 1");
        chainMethod2();
    }

    private void chainMethod2() {
        System.out.println("RecursiveClass: Chain method call 2");
        chainMethod3();
    }

    private void chainMethod3() {
        System.out.println("RecursiveClass: Chain method call 3");
    }
}

// Helper class for ComplexServiceImpl
class HelperClass {
    public void helperMethod(String data) {
        System.out.println("HelperClass: Helping with data: " + data);
    }

    public void complexHelperMethod(String data) {
        System.out.println("HelperClass: Complex help with data: " + data);
    }
}

// Another class with dependencies
class DependencyClass {
    public void dependentMethod(String data) {
        System.out.println("DependencyClass: Dependent method called with: " + data);
    }

    public void anotherDependencyMethod() {
        System.out.println("DependencyClass: Another dependency method");
    }
}

// Static utility class with static methods
class UtilityClass {
    public static void staticMethod() {
        System.out.println("UtilityClass: Static method called");
    }

    public static void staticMethodWithDependency(HelperClass helper) {
        helper.helperMethod("StaticDependency");
    }
}

// Inheritance with abstract class and generics
class AdvancedDataHandler extends AbstractDataHandler<Map<String, Integer>> {

    @Override
    public Map<String, Integer> handleMore(Map<String, Integer> data) {
        System.out.println("AdvancedDataHandler: Handling Map data.");
        return data;
    }

    public void specialDataHandling() {
        System.out.println("AdvancedDataHandler: Special handling logic.");
    }
}

// Interface with multiple inheritance
interface MultiInterface extends Service, DataHandler<Integer> {
    void multiMethod();
}

// Concrete class implementing multiple interfaces
class MultiServiceImpl implements MultiInterface {

    public void process(String data) {
        System.out.println("MultiServiceImpl: Processing in multi-service: " + data);
    }


    public String getInfo() {
        return "MultiServiceImpl Info";
    }


    public Integer handle(Integer data) {
        System.out.println("MultiServiceImpl: Handling integer data: " + data);
        return data;
    }


    public void multiMethod() {
        System.out.println("MultiServiceImpl: Executing multi-method");
    }

    public void multiCall() {
        System.out.println("MultiServiceImpl: Calling other methods");
        multiMethod();
        process("MultiData");
    }
}



