package com.supernova.orchestrator.commands;

import com.supernova.orchestrator.DependencyGraph;
import java.util.Map;

public class ListCommand {
    public static void execute() {
        DependencyGraph graph = DependencyGraph.getInstance();
        Map<String, String> packages = graph.getInstalledPackages();

        if (packages.isEmpty()) {
            System.out.println("No packages installed.");
        } else {
            System.out.println("Installed packages:");
            for (Map.Entry<String, String> entry : packages.entrySet()) {
                System.out.println(entry.getKey() + " " + entry.getValue());
            }
        }
    }
}
