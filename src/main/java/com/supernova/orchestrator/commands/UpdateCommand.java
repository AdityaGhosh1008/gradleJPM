package com.supernova.orchestrator.commands;

import com.supernova.orchestrator.DependencyGraph;
import java.io.IOException;

public class UpdateCommand {
    public static void execute() {
        try {
            DependencyGraph graph = DependencyGraph.getInstance();

            // TODO: Check for newer versions from sources
            // For now, just save the lockfile
            graph.saveLockfile("lockfile.json");

            System.out.println("Dependencies updated.");
        } catch (IOException e) {
            System.err.println("Error updating dependencies: " + e.getMessage());
        }
    }
}
