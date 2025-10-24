package com.supernova.orchestrator.commands;

import com.supernova.orchestrator.DependencyGraph;
import com.supernova.orchestrator.BuildGradleManager;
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

            // Update build.gradle.kts
            updateBuildGradle(packageName);

            System.out.println("Package uninstalled: " + packageName);
        } catch (IOException e) {
            System.err.println("Error uninstalling package: " + e.getMessage());
        }
    }

    private static void updateBuildGradle(String packageName) {
        try {
            BuildGradleManager gradleManager = new BuildGradleManager();
            gradleManager.removeDependency(packageName);
            gradleManager.save();
            System.out.println("Updated build.gradle.kts for " + packageName);
        } catch (Exception e) {
            System.err.println("Error updating build.gradle.kts: " + e.getMessage());
        }
    }
}
