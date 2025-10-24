package com.supernova.orchestrator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class DependencyGraph {
    private static DependencyGraph instance;
    private Map<String, String> installedPackages;
    private ObjectMapper mapper;

    private DependencyGraph() {
        this.installedPackages = new HashMap<>();
        this.mapper = new ObjectMapper();
    }

    public static DependencyGraph getInstance() {
        if (instance == null) {
            instance = new DependencyGraph();
            try {
                instance.loadLockfile("lockfile.json");
            } catch (IOException e) {
                // Ignore if lockfile doesn't exist
            }
        }
        return instance;
    }

    public void addPackage(String name, String version) throws DependencyConflictException {
        if (installedPackages.containsKey(name) && !installedPackages.get(name).equals(version)) {
            throw new DependencyConflictException("Version conflict for package: " + name + ". Existing: " + installedPackages.get(name) + ", New: " + version);
        }
        installedPackages.put(name, version);
    }

    public void removePackage(String name) {
        installedPackages.remove(name);
    }

    public Map<String, String> getInstalledPackages() {
        return installedPackages;
    }

    public void saveLockfile(String path) throws IOException {
        ObjectNode lockfile = mapper.createObjectNode();
        ObjectNode deps = mapper.createObjectNode();
        for (Map.Entry<String, String> entry : installedPackages.entrySet()) {
            deps.put(entry.getKey(), entry.getValue());
        }
        lockfile.set("dependencies", deps);
        mapper.writeValue(new File(path), lockfile);
    }

    public void loadLockfile(String path) throws IOException {
        ObjectNode lockfile = (ObjectNode) mapper.readTree(new File(path));
        ObjectNode deps = (ObjectNode) lockfile.get("dependencies");
        if (deps != null) {
            deps.fields().forEachRemaining(entry -> installedPackages.put(entry.getKey(), entry.getValue().asText()));
        }
    }

    // New method to resolve transitive dependencies
    public void resolveTransitiveDependencies(PackageMetadata meta) throws DependencyConflictException {
        resolveTransitiveDependenciesRecursive(meta, new java.util.HashSet<>());
    }

    private void resolveTransitiveDependenciesRecursive(PackageMetadata meta, java.util.Set<String> visited) throws DependencyConflictException {
        if (visited.contains(meta.getName())) {
            return; // Avoid cycles
        }
        visited.add(meta.getName());

        if (meta.getDependencies() != null) {
            for (Map.Entry<String, String> dep : meta.getDependencies().entrySet()) {
                addPackage(dep.getKey(), dep.getValue());
                // For Maven packages, we need to fetch their POM as well
                if (dep.getKey().contains(".")) { // Assuming Maven format
                    String[] parts = dep.getKey().split(":");
                    if (parts.length == 2) {
                        String depGroupId = parts[0];
                        String depArtifactId = parts[1];
                        try {
                            PackageMetadata depMeta = fetchPomForDependency(depGroupId, depArtifactId, dep.getValue());
                            resolveTransitiveDependenciesRecursive(depMeta, visited);
                        } catch (Exception e) {
                            // If can't fetch, just add the direct dependency
                        }
                    }
                }
            }
        }
        addPackage(meta.getName(), meta.getVersion());
    }

    private PackageMetadata fetchPomForDependency(String groupId, String artifactId, String version) throws IOException {
        // Similar to fetchPomAndCreateMeta in InstallCommand
        String pomUrl = "https://repo1.maven.org/maven2/" + groupId.replace(".", "/") + "/" + artifactId + "/" + version + "/" + artifactId + "-" + version + ".pom";
        URL url = new URL(pomUrl);
        String pomContent = new String(url.openStream().readAllBytes());

        Map<String, String> dependencies = new java.util.HashMap<>();
        int start = pomContent.indexOf("<dependencies>");
        if (start != -1) {
            int end = pomContent.indexOf("</dependencies>", start);
            String depsSection = pomContent.substring(start, end + 15);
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

    public static class DependencyConflictException extends Exception {
        public DependencyConflictException(String message) {
            super(message);
        }
    }
}
