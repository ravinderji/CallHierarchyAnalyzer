package codetumblr.callhierarchy;

import codetumblr.callhierarchy.main.JCallHierarchy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.util.Map;

import static org.junit.Assert.*;

public class JCallHierarchyTest {
    private static final Logger logger = LogManager.getLogger(JCallHierarchyTest.class);
    
    private static final String TEST_CLASS = "codetumblr.poc.monolith.MonolithEntryPoint";
    private static final String[] TEST_PACKAGES = {"codetumblr.poc"};
    private static final String POM_PATH = JCallHierarchyTest.class.getClassLoader().getResource("call_graph_config_pom.xml").getPath();
    
    private JCallHierarchy hierarchy;
    
    @Before
    public void setUp() {
        hierarchy = new JCallHierarchy();
        logger.debug("Test setup completed");
    }
    
    @After
    public void tearDown() {
        // Clean existing JAR directories to force POM dependency resolution
        cleanCallGraphConfigDirectories();
        logger.debug("Test cleanup completed");
    }
    
    @Test
    public void testAnalyzeLinkedMethodCallsWithoutExcel() {
        try {
            hierarchy.analyzeAndPrintOnlyLinkedMethodCalls(TEST_CLASS, TEST_PACKAGES, POM_PATH, null, false);
            logger.info("Successfully analyzed linked method calls without Excel");
        } catch (Exception e) {
            fail("Should not throw exception: " + e.getMessage());
        }
    }
    
    @Test
    public void testAnalyzeLinkedMethodCallsWithExcel() {
        try {
            hierarchy.analyzeAndPrintOnlyLinkedMethodCalls(TEST_CLASS, TEST_PACKAGES, POM_PATH, null, true);
            
            File excelFile = new File("linked_call_hierarchy.xlsx");
            assertTrue("Excel file should be created", excelFile.exists());
            assertTrue("Excel file should not be empty", excelFile.length() > 0);
            
            // Cleanup
            excelFile.delete();
            logger.info("Successfully analyzed linked method calls with Excel");
        } catch (Exception e) {
            fail("Should not throw exception: " + e.getMessage());
        }
    }
    
    @Test
    public void testAnalyzeAllMethodCallsWithoutExcel() {
        try {
            hierarchy.analyzeAndPrintAllMethodCalls(TEST_CLASS, TEST_PACKAGES, POM_PATH, null, false);
            logger.info("Successfully analyzed all method calls without Excel");
        } catch (Exception e) {
            fail("Should not throw exception: " + e.getMessage());
        }
    }
    
    @Test
    public void testAnalyzeAllMethodCallsWithExcel() {
        try {
            hierarchy.analyzeAndPrintAllMethodCalls(TEST_CLASS, TEST_PACKAGES, POM_PATH, null, true);
            
            File excelFile = new File("all_call_hierarchy.xlsx");
            assertTrue("Excel file should be created", excelFile.exists());
            assertTrue("Excel file should not be empty", excelFile.length() > 0);
            
            // Cleanup
            excelFile.delete();
            logger.info("Successfully analyzed all method calls with Excel");
        } catch (Exception e) {
            fail("Should not throw exception: " + e.getMessage());
        }
    }
    
    @Test
    public void testGetOnlyLinkedClassesAndMethods() {
        Map<String, Record> records = hierarchy.getOnlyLinkedClassesAndMethods(TEST_CLASS, TEST_PACKAGES, POM_PATH, null);
        
        assertNotNull("Records should not be null", records);
        assertFalse("Records should not be empty", records.isEmpty());
        
        // Verify record structure
        for (Map.Entry<String, Record> entry : records.entrySet()) {
            String signature = entry.getKey();
            Record record = entry.getValue();
            
            assertNotNull("Signature should not be null", signature);
            assertNotNull("Record should not be null", record);
            assertNotNull("Caller class should not be null", record.getCallerClass());
            assertNotNull("Caller method should not be null", record.getCallerMethod());
            assertTrue("Level should be non-negative", record.getLevel() >= 0);
        }
        
        logger.info("Successfully retrieved {} linked method records", records.size());
    }
    
    @Test
    public void testGetAllTraversedClassesAndMethods() {
        Map<String, Record> records = hierarchy.getAllTraversedClassesAndMethods(TEST_CLASS, TEST_PACKAGES, POM_PATH, null);
        
        assertNotNull("Records should not be null", records);
        assertFalse("Records should not be empty", records.isEmpty());
        
        // Verify record structure
        for (Map.Entry<String, Record> entry : records.entrySet()) {
            String signature = entry.getKey();
            Record record = entry.getValue();
            
            assertNotNull("Signature should not be null", signature);
            assertNotNull("Record should not be null", record);
            assertTrue("Level should be non-negative", record.getLevel() >= 0);
        }
        
        logger.info("Successfully retrieved {} traversed method records", records.size());
    }
    
    @Test
    public void testExportLinkedMethodsToExcel() {
        String fileName = "test_linked_hierarchy.xlsx";
        
        try {
            hierarchy.exportOnlyLinkedMethodCallsToExcel(TEST_CLASS, TEST_PACKAGES, null, POM_PATH, null, fileName);
            
            File excelFile = new File(fileName);
            assertTrue("Excel file should be created", excelFile.exists());
            assertTrue("Excel file should not be empty", excelFile.length() > 0);
            
            // Cleanup
            excelFile.delete();
            logger.info("Successfully exported linked methods to Excel: {}", fileName);
        } catch (Exception e) {
            fail("Should not throw exception: " + e.getMessage());
        }
    }
    
    @Test
    public void testExportAllMethodsToExcel() {
        String fileName = "test_all_hierarchy.xlsx";
        
        try {
            hierarchy.exportAllMethodCallsToExcel(TEST_CLASS, TEST_PACKAGES, null, POM_PATH, null, fileName);
            
            File excelFile = new File(fileName);
            assertTrue("Excel file should be created", excelFile.exists());
            assertTrue("Excel file should not be empty", excelFile.length() > 0);
            
            // Cleanup
            excelFile.delete();
            logger.info("Successfully exported all methods to Excel: {}", fileName);
        } catch (Exception e) {
            fail("Should not throw exception: " + e.getMessage());
        }
    }
    
    @Test
    public void testBuilderAnalyzeLinkedOnly() {
        try {
            JCallHierarchy.builder()
                .className(TEST_CLASS)
                .packages(TEST_PACKAGES)
                .pomFile(POM_PATH)
                .generateExcel(false)
                .analyzeLinkedOnly();
            logger.info("Successfully tested Builder pattern for linked analysis");
        } catch (Exception e) {
            fail("Should not throw exception: " + e.getMessage());
        }
    }
    
    @Test
    public void testBuilderAnalyzeAll() {
        try {
            JCallHierarchy.builder()
                .className(TEST_CLASS)
                .packages(TEST_PACKAGES)
                .pomFile(POM_PATH)
                .generateExcel(false)
                .analyzeAll();
            logger.info("Successfully tested Builder pattern for all analysis");
        } catch (Exception e) {
            fail("Should not throw exception: " + e.getMessage());
        }
    }
    
    @Test(expected = RuntimeException.class)
    public void testNullClassNameThrowsException() {
        hierarchy.analyzeAndPrintOnlyLinkedMethodCalls(null, TEST_PACKAGES, POM_PATH, null, false);
    }
    
    @Test(expected = RuntimeException.class)
    public void testInvalidClassNameThrowsException() {
        hierarchy.analyzeAndPrintOnlyLinkedMethodCalls("invalid.class.Name", TEST_PACKAGES, POM_PATH, null, false);
    }
    
    @Test(expected = RuntimeException.class)
    public void testInvalidPomPathThrowsException() {
        hierarchy.analyzeAndPrintOnlyLinkedMethodCalls(TEST_CLASS, TEST_PACKAGES, "/invalid/pom/path.xml", null, false);
    }
    
    private void cleanCallGraphConfigDirectories() {
        try {
            String currentDir = new File(getClass().getProtectionDomain().getCodeSource().getLocation().toURI()).getParent();
            File configDir = new File(currentDir, "call_graph_config");
            if (configDir.exists()) {
                deleteDirectory(configDir);
            }
        } catch (Exception e) {
            // Ignore cleanup errors
        }
    }
    
    private void deleteDirectory(File dir) {
        if (dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    deleteDirectory(file);
                }
            }
        }
        dir.delete();
    }
    
    @Test
    public void testEmptyPackageFilter() {
        try {
            hierarchy.analyzeAndPrintOnlyLinkedMethodCalls(TEST_CLASS, new String[]{}, POM_PATH, null, false);
            logger.info("Successfully handled empty package filter");
        } catch (Exception e) {
            fail("Should not throw exception: " + e.getMessage());
        }
    }
    
    @Test
    public void testNullPackageFilter() {
        try {
            hierarchy.analyzeAndPrintOnlyLinkedMethodCalls(TEST_CLASS, null, POM_PATH, null, false);
            logger.info("Successfully handled null package filter");
        } catch (Exception e) {
            fail("Should not throw exception: " + e.getMessage());
        }
    }
    
    @Test
    public void testClassNameWithClassSuffix() {
        try {
            hierarchy.analyzeAndPrintOnlyLinkedMethodCalls(TEST_CLASS + ".class", TEST_PACKAGES, POM_PATH, null, false);
            logger.info("Successfully handled class name with .class suffix");
        } catch (Exception e) {
            fail("Should not throw exception: " + e.getMessage());
        }
    }
    
    @Test
    public void testMultiplePackageFilters() {
        String[] multiplePackages = {"codetumblr.poc", "java.lang", "java.util"};
        
        try {
            hierarchy.analyzeAndPrintOnlyLinkedMethodCalls(TEST_CLASS, multiplePackages, POM_PATH, null, false);
            logger.info("Successfully handled multiple package filters");
        } catch (Exception e) {
            fail("Should not throw exception: " + e.getMessage());
        }
    }
    
    @Test
    public void testOverloadedMethods() {
        try {
            // Test all overloaded versions
            hierarchy.analyzeAndPrintOnlyLinkedMethodCalls(TEST_CLASS, TEST_PACKAGES, POM_PATH, null);
            hierarchy.analyzeAndPrintOnlyLinkedMethodCalls(TEST_CLASS, TEST_PACKAGES, null, POM_PATH, null, false);
            logger.info("Successfully tested overloaded methods");
        } catch (Exception e) {
            fail("Should not throw exception: " + e.getMessage());
        }
    }
    
    @Test(timeout = 60000) // 60 seconds timeout
    public void testPerformance() {
        long startTime = System.currentTimeMillis();
        
        try {
            hierarchy.analyzeAndPrintOnlyLinkedMethodCalls(TEST_CLASS, TEST_PACKAGES, POM_PATH, null, false);
            
            long executionTime = System.currentTimeMillis() - startTime;
            logger.info("Analysis completed in {} ms", executionTime);
            
            assertTrue("Analysis should complete within 60 seconds", executionTime < 60000);
        } catch (Exception e) {
            fail("Should not throw exception: " + e.getMessage());
        }
    }
    
    @Test
    public void testCompleteWorkflowLinked() {
        String fileName = "integration_test_linked.xlsx";
        
        try {
            // Step 1: Analyze and get records
            Map<String, Record> records = hierarchy.getOnlyLinkedClassesAndMethods(TEST_CLASS, TEST_PACKAGES, POM_PATH, null);
            assertNotNull(records);
            assertFalse(records.isEmpty());
            
            // Step 2: Export to Excel
            hierarchy.exportOnlyLinkedMethodCallsToExcel(TEST_CLASS, TEST_PACKAGES, null, POM_PATH, null, fileName);
            
            // Step 3: Verify Excel file
            File excelFile = new File(fileName);
            assertTrue(excelFile.exists());
            assertTrue(excelFile.length() > 0);
            
            // Cleanup
            excelFile.delete();
            
            logger.info("Complete workflow test passed - {} records, Excel file created", records.size());
        } catch (Exception e) {
            fail("Should not throw exception: " + e.getMessage());
        }
    }
    
    @Test
    public void testCompleteWorkflowAll() {
        String fileName = "integration_test_all.xlsx";
        
        try {
            // Step 1: Analyze and get records
            Map<String, Record> records = hierarchy.getAllTraversedClassesAndMethods(TEST_CLASS, TEST_PACKAGES, POM_PATH, null);
            assertNotNull(records);
            assertFalse(records.isEmpty());
            
            // Step 2: Export to Excel
            hierarchy.exportAllMethodCallsToExcel(TEST_CLASS, TEST_PACKAGES, null, POM_PATH, null, fileName);
            
            // Step 3: Verify Excel file
            File excelFile = new File(fileName);
            assertTrue(excelFile.exists());
            assertTrue(excelFile.length() > 0);
            
            // Cleanup
            excelFile.delete();
            
            logger.info("Complete workflow test passed - {} records, Excel file created", records.size());
        } catch (Exception e) {
            fail("Should not throw exception: " + e.getMessage());
        }
    }
}