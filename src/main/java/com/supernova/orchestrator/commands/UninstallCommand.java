package com.supernova.orchestrator.commands;

import com.supernova.orchestrator.DependencyGraph;
import com.supernova.orchestrator.PomXmlManager;
import java.io.IOException;

public class UninstallCommand {
    public static void execute(String packageName) {
        try {
            DependencyGraph graph = DependencyGraph.getInstance();

            // Remove from graph
            graph.removePackage(packageName);

            // Remove artifacts
            java.nio.file.Files.deleteIfExists(java.nio.file.Paths.get("local-repo/" + packageName + ".jar"));

            // Update lockfile
            graph.saveLockfile("lockfile.json");

            // Update pom.xml
            updatePomXml(packageName);

            System.out.println("Package uninstalled: " + packageName);
        } catch (IOException e) {
            System.err.println("Error uninstalling package: " + e.getMessage());
        }
    }

    private static void updatePomXml(String packageName) {
        try {
            PomXmlManager pomManager = new PomXmlManager();
            pomManager.removeDependency(packageName);
            pomManager.save();
            System.out.println("Updated pom.xml for " + packageName);
        } catch (Exception e) {
            System.err.println("Error updating pom.xml: " + e.getMessage());
        }
    }
}
