package com.supernova.orchestrator.commands;

import com.supernova.orchestrator.DependencyGraph;
import com.supernova.orchestrator.PackageMetadata;
import com.supernova.orchestrator.BuildGradleManager;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;

public class InstallCommand {
    private static final ObjectMapper mapper = new ObjectMapper();

    public static void execute(String packageName) {
        try {
            DependencyGraph graph = DependencyGraph.getInstance();

            PackageMetadata meta = null;
            String groupId = "com.example";
            String artifactId = packageName;
            String version = null;

            // Check if it's a Maven coordinate (groupId:artifactId:version)
            if (packageName.contains(":")) {
                String[] parts = packageName.split(":");
                if (parts.length == 3) {
                    groupId = parts[0];
                    artifactId = parts[1];
                    version = parts[2];
                } else {
                    System.out.println("Invalid Maven coordinate format. Use groupId:artifactId:version");
                    return;
                }
            } else {
                // Try local first
                File metaFile = new File("local-repo/" + packageName + "/pkg-meta.json");
                if (metaFile.exists()) {
                    meta = mapper.readValue(metaFile, PackageMetadata.class);
                    groupId = "com.example"; // Default for local
                    artifactId = meta.getName();
                    version = meta.getVersion();
                } else {
                    // Fetch from Maven Central
                    System.out.println("Package not found locally, attempting to fetch from Maven Central...");
                    if (!fetchFromMavenCentral(groupId, artifactId, version)) {
                        System.out.println("Failed to fetch from Maven Central.");
                        return;
                    }
                    // Fetch POM to get transitive dependencies
                    meta = fetchPomAndCreateMeta(groupId, artifactId, version);
                }
            }

            // Resolve transitive dependencies and check for conflicts
            graph.resolveTransitiveDependencies(meta);

            // Download and copy JAR if from Maven
            if (packageName.contains(":")) {
                downloadJar(groupId, artifactId, version);
            }

            // Update lockfile
            graph.saveLockfile("lockfile.json");

            // Update build.gradle.kts
            updateBuildGradle(groupId, artifactId, version);

            System.out.println("Package installed: " + groupId + ":" + artifactId + ":" + version);
        } catch (DependencyGraph.DependencyConflictException e) {
            System.err.println("Installation failed: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Error installing package: " + e.getMessage());
        }
    }

    private static boolean fetchFromMavenCentral(String groupId, String artifactId, String version) {
        // For simplicity, assume version is provided or use latest
        if (version == null) {
            System.out.println("Version required for Maven Central packages.");
            return false;
        }
        return downloadJar(groupId, artifactId, version);
    }

    private static boolean downloadJar(String groupId, String artifactId, String version) {
        try {
            String jarUrl = "https://repo1.maven.org/maven2/" + groupId.replace(".", "/") + "/" + artifactId + "/" + version + "/" + artifactId + "-" + version + ".jar";
            URL url = new URL(jarUrl);
            Files.copy(url.openStream(), Paths.get("local-repo/" + artifactId + ".jar"));
            return true;
        } catch (Exception e) {
            System.err.println("Error downloading JAR: " + e.getMessage());
            return false;
        }
    }

    private static void resolveDependencies(PackageMetadata meta, DependencyGraph graph) throws DependencyGraph.DependencyConflictException {
        if (meta.getDependencies() != null) {
            for (var dep : meta.getDependencies().entrySet()) {
                // Recursively resolve transitive dependencies (simplified)
                graph.addPackage(dep.getKey(), dep.getValue());
            }
        }
        graph.addPackage(meta.getName(), meta.getVersion());
    }

    private static PackageMetadata fetchPomAndCreateMeta(String groupId, String artifactId, String version) throws IOException {
        String pomUrl = "https://repo1.maven.org/maven2/" + groupId.replace(".", "/") + "/" + artifactId + "/" + version + "/" + artifactId + "-" + version + ".pom";
        URL url = new URL(pomUrl);
        String pomContent = new String(url.openStream().readAllBytes());

        // Parse POM XML (simplified parsing)
        Map<String, String> dependencies = new java.util.HashMap<>();
        int start = pomContent.indexOf("<dependencies>");
        if (start != -1) {
            int end = pomContent.indexOf("</dependencies>", start);
            String depsSection = pomContent.substring(start, end + 15);
            // Simple regex to find dependencies
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("<dependency>.*?<groupId>(.*?)</groupId>.*?<artifactId>(.*?)</artifactId>.*?<version>(.*?)</version>.*?</dependency>");
            java.util.regex.Matcher matcher = pattern.matcher(depsSection);
            while (matcher.find()) {
                String depGroupId = matcher.group(1);
                String depArtifactId = matcher.group(2);
                String depVersion = matcher.group(3);
                dependencies.put(depGroupId + ":" + depArtifactId, depVersion);
            }
        }

        PackageMetadata meta = new PackageMetadata();
        meta.setName(artifactId);
        meta.setVersion(version);
        meta.setDependencies(dependencies);
        return meta;
    }

    private static void updateBuildGradle(String groupId, String artifactId, String version) {
        try {
            BuildGradleManager gradleManager = new BuildGradleManager();
            gradleManager.addDependency(groupId, artifactId, version);
            gradleManager.save();
            System.out.println("Updated build.gradle.kts for " + groupId + ":" + artifactId);
        } catch (Exception e) {
            System.err.println("Error updating build.gradle.kts: " + e.getMessage());
        }
    }
}
