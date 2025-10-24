package com.supernova.orchestrator.commands;

import com.supernova.orchestrator.PackageMetadata;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class SearchCommand {
    private static final ObjectMapper mapper = new ObjectMapper();

    public static void execute(String query) {
        // Search in local-repo first
        searchLocal(query);

        // Then search Maven Central
        searchMavenCentral(query);
    }

    private static void searchLocal(String query) {
        File localRepo = new File("local-repo");
        if (!localRepo.exists()) {
            return;
        }

        File[] packages = localRepo.listFiles(File::isDirectory);
        if (packages != null) {
            for (File pkgDir : packages) {
                File metaFile = new File(pkgDir, "pkg-meta.json");
                if (metaFile.exists()) {
                    try {
                        PackageMetadata meta = mapper.readValue(metaFile, PackageMetadata.class);
                        if (meta.getName().contains(query) || (meta.getDescription() != null && meta.getDescription().contains(query))) {
                            System.out.println("[Local] " + meta.getName() + " " + meta.getVersion() + " - " + meta.getDescription());
                        }
                    } catch (IOException e) {
                        // Ignore
                    }
                }
            }
        }
    }

    private static void searchMavenCentral(String query) {
        try {
            String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8.toString());
            URL url = new URL("https://search.maven.org/solrsearch/select?q=" + encodedQuery + "&rows=20&wt=json");
            Scanner scanner = new Scanner(url.openStream());
            StringBuilder response = new StringBuilder();
            while (scanner.hasNext()) {
                response.append(scanner.nextLine());
            }
            scanner.close();

            // Parse JSON response (simplified, assuming basic structure)
            String json = response.toString();
            int start = json.indexOf("\"docs\":[") + 8;
            int end = json.lastIndexOf("]}");
            if (start > 8 && end > start) {
                String docs = json.substring(start, end);
                String[] items = docs.split("\\},\\{");
                for (String item : items) {
                    String g = extractValue(item, "\"g\":\"", "\"");
                    String a = extractValue(item, "\"a\":\"", "\"");
                    String v = extractValue(item, "\"v\":\"", "\"");
                    String d = extractValue(item, "\"d\":\"", "\"");
                    if (g != null && a != null && v != null) {
                        System.out.println("[Maven Central] " + g + ":" + a + " " + v + " - " + (d != null ? d : ""));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error searching Maven Central: " + e.getMessage());
        }
    }

    private static String extractValue(String json, String startTag, String endTag) {
        int start = json.indexOf(startTag);
        if (start == -1) return null;
        start += startTag.length();
        int end = json.indexOf(endTag, start);
        if (end == -1) return null;
        return json.substring(start, end);
    }
}
