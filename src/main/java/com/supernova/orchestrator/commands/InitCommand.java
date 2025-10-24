package com.supernova.orchestrator.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class InitCommand {
    private static final ObjectMapper mapper = new ObjectMapper();

    public static void execute() {
        try {
            // Create directories
            Files.createDirectories(Paths.get("local-repo"));
            Files.createDirectories(Paths.get("packages"));

            // Create pkg-meta.json
            ObjectNode meta = mapper.createObjectNode();
            meta.put("name", "my-project");
            meta.put("version", "1.0.0");
            meta.put("author", "Your Name");
            meta.put("license", "MIT");
            meta.put("description", "A sample Java project");
            meta.set("dependencies", mapper.createObjectNode());
            meta.set("scripts", mapper.createObjectNode());
            mapper.writeValue(new File("pkg-meta.json"), meta);

            // Create pom.xml for the project
            String pomContent = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<project xmlns=\"http://maven.apache.org/POM/4.0.0\"\n" +
                "         xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"\n" +
                "         xsi:schemaLocation=\"http://maven.apache.org/POM/4.0.0\n" +
                "         http://maven.apache.org/xsd/maven-4.0.0.xsd\">\n" +
                "    <modelVersion>4.0.0</modelVersion>\n" +
                "    <groupId>com.example</groupId>\n" +
                "    <artifactId>my-project</artifactId>\n" +
                "    <version>1.0.0</version>\n" +
                "    <properties>\n" +
                "        <maven.compiler.source>11</maven.compiler.source>\n" +
                "        <maven.compiler.target>11</maven.compiler.target>\n" +
                "    </properties>\n" +
                "    <dependencies>\n" +
                "    </dependencies>\n" +
                "</project>";
            Files.write(Paths.get("pom.xml"), pomContent.getBytes());

            // Create lockfile.json
            ObjectNode lockfile = mapper.createObjectNode();
            lockfile.set("dependencies", mapper.createObjectNode());
            mapper.writeValue(new File("lockfile.json"), lockfile);

            // Create .gitignore
            String gitignore = "target/\n*.class\nlockfile.json\nlocal-repo/";
            Files.write(Paths.get(".gitignore"), gitignore.getBytes());

            System.out.println("Project initialized successfully.");
        } catch (IOException e) {
            System.err.println("Error initializing project: " + e.getMessage());
        }
    }
}
