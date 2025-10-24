package com.supernova.orchestrator.commands;

import com.supernova.orchestrator.PackageMetadata;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;

public class RunCommand {
    private static final ObjectMapper mapper = new ObjectMapper();

    public static void execute(String script) {
        // Find the script in pkg-meta.json
        File metaFile = new File("pkg-meta.json");
        if (!metaFile.exists()) {
            System.out.println("No project metadata found.");
            return;
        }

        try {
            PackageMetadata meta = mapper.readValue(metaFile, PackageMetadata.class);
            if (meta.getScripts() != null && meta.getScripts().containsKey(script)) {
                String command = meta.getScripts().get(script);
                // For simplicity, run mvn command
                if (command.startsWith("mvn")) {
                    // Run Maven command
                    System.out.println("Running: " + command);
                    // TODO: Execute the command
                } else {
                    System.out.println("Script: " + command);
                }
            } else {
                System.out.println("Script not found: " + script);
            }
        } catch (IOException e) {
            System.err.println("Error reading metadata: " + e.getMessage());
        }
    }
}
