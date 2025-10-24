package com.supernova.orchestrator;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class BuildGradleManager {
    private Map<String, String> dependencies = new HashMap<>();

    public BuildGradleManager() throws IOException {
        loadBuildGradle();
    }

    private void loadBuildGradle() throws IOException {
        if (Files.exists(Paths.get("build.gradle.kts"))) {
            // For simplicity, assume we regenerate the file
        }
    }

    public void addDependency(String groupId, String artifactId, String version) {
        dependencies.put(artifactId, groupId + ":" + artifactId + ":" + version);
    }

    public void removeDependency(String artifactId) {
        dependencies.remove(artifactId);
    }

    public void save() throws IOException {
        StringBuilder content = new StringBuilder();
        content.append("plugins {\n");
        content.append("    java\n");
        content.append("    application\n");
        content.append("}\n\n");
        content.append("group = \"com.example\"\n");
        content.append("version = \"1.0.0\"\n\n");
        content.append("java {\n");
        content.append("    sourceCompatibility = JavaVersion.VERSION_11\n");
        content.append("    targetCompatibility = JavaVersion.VERSION_11\n");
        content.append("}\n\n");
        content.append("repositories {\n");
        content.append("    mavenCentral()\n");
        content.append("}\n\n");
        content.append("dependencies {\n");
        for (String dep : dependencies.values()) {
            content.append("    implementation(\"").append(dep).append("\")\n");
        }
        content.append("}\n\n");
        content.append("application {\n");
        content.append("    mainClass.set(\"com.example.Main\")\n");
        content.append("}\n");

        try (FileWriter writer = new FileWriter("build.gradle.kts")) {
            writer.write(content.toString());
        }
    }
}
