package codetumblr.poc.callhierarchy;

import codetumblr.poc.callhierarchy.main.JCallHierarchy;

import java.util.Map;
import java.util.Set;

public class JCallHierarchyTestV1 {
    public static void main(String[] args) {
        JCallHierarchy hierarchy = new JCallHierarchy();
        hierarchy.analyzeAndPrintOnlyLinkedMethodCalls("codetumblr.poc.monolith.MonolithEntryPoint", new String[]{"codetumblr.poc"}, 
                "/Users/techlearner/Documents/workspace/Callgraph_poc/src/main/resources/call_graph_config_pom.xml",
                null);

        Map<String, Record> records  = hierarchy.getOnlyLinkedClassesAndMethods("codetumblr.poc.monolith.MonolithEntryPoint",  new String[]{"codetumblr.poc"}, 
                "/Users/techlearner/Documents/workspace/Callgraph_poc/src/main/resources/call_graph_config_pom.xml",
                null);
        System.out.println(records);
    }
}
