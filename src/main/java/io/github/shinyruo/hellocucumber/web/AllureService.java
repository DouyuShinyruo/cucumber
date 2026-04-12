package io.github.shinyruo.hellocucumber.web;

import io.javalin.http.Context;
import lombok.extern.log4j.Log4j2;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Log4j2
public class AllureService {

    private static final String ALLURE_RESULTS_DIR = "allure-results";
    private static final String ALLURE_REPORT_DIR = "allure-report";

    public void listResults(Context ctx) {
        try {
            File resultsDir = new File(ALLURE_RESULTS_DIR);
            if (!resultsDir.exists() || !resultsDir.isDirectory()) {
                ctx.json(List.of());
                return;
            }

            List<String> jsonFiles = new ArrayList<>();
            try (Stream<Path> paths = Files.walk(Paths.get(ALLURE_RESULTS_DIR))) {
                paths.filter(Files::isRegularFile)
                     .filter(p -> p.toString().endsWith(".json"))
                     .forEach(p -> jsonFiles.add(p.getFileName().toString()));
            }

            ctx.json(jsonFiles);
        } catch (IOException e) {
            log.error("Failed to list allure results", e);
            ctx.status(500).result("Failed to list allure results: " + e.getMessage());
        }
    }

    public void getResultFile(Context ctx) {
        String filename = ctx.pathParam("filename");

        // Security check: prevent path traversal
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\")
                || filename.contains("\0") || !filename.endsWith(".json")) {
            ctx.status(400).result("Invalid filename");
            return;
        }

        Path filePath = Paths.get(ALLURE_RESULTS_DIR, filename);
        if (!Files.exists(filePath)) {
            ctx.status(404).result("File not found");
            return;
        }

        try {
            String content = Files.readString(filePath);
            ctx.contentType("application/json");
            ctx.result(content);
        } catch (IOException e) {
            log.error("Failed to read allure result file: {}", filename, e);
            ctx.status(500).result("Failed to read file: " + e.getMessage());
        }
    }

    public void generateReport(Context ctx) {
        try {
            // Check if allure CLI is available
            ProcessBuilder pb = new ProcessBuilder("allure", "--version");
            Process versionProcess = pb.start();
            boolean allureAvailable = versionProcess.waitFor() == 0;

            if (!allureAvailable) {
                ctx.json(List.of(
                    "Allure CLI not found. Please install it first:",
                    "  - Windows: scoop install allure",
                    "  - macOS: brew install allure",
                    "  - Linux: see https://docs.qameta.io/allure/"
                ));
                return;
            }

            // Generate HTML report
            ProcessBuilder generatePb = new ProcessBuilder(
                "allure", "generate", ALLURE_RESULTS_DIR, "-o", "allure-report", "--clean"
            );
            generatePb.redirectErrorStream(true);
            Process generateProcess = generatePb.start();

            String output = new String(generateProcess.getInputStream().readAllBytes());
            int exitCode = generateProcess.waitFor();

            if (exitCode == 0) {
                ctx.json(Map.of("status", "ok", "message", "Allure report generated successfully"));
            } else {
                ctx.status(500).result("Failed to generate report: " + output);
            }
        } catch (IOException | InterruptedException e) {
            log.error("Failed to generate allure report", e);
            ctx.status(500).result("Error: " + e.getMessage());
        }
    }

    public void serveReport(Context ctx) {
        File reportDir = new File(ALLURE_REPORT_DIR);
        if (!reportDir.exists() || !reportDir.isDirectory()) {
            ctx.status(404).result("Allure report not generated yet. Call POST /api/allure/generate first.");
            return;
        }

        // Serve index.html for the root path
        String path = ctx.pathParam("path");
        if (path == null || path.isEmpty() || path.equals("/")) {
            path = "index.html";
        }

        // Prevent path traversal
        Path filePath = Paths.get(ALLURE_REPORT_DIR, path).normalize();
        if (!filePath.startsWith(Paths.get(ALLURE_REPORT_DIR).normalize())) {
            ctx.status(403).result("Forbidden");
            return;
        }

        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            ctx.status(404).result("File not found: " + path);
            return;
        }

        try {
            String content = Files.readString(filePath);
            if (path.endsWith(".html")) {
                ctx.contentType("text/html");
            } else if (path.endsWith(".js")) {
                ctx.contentType("application/javascript");
            } else if (path.endsWith(".css")) {
                ctx.contentType("text/css");
            } else {
                ctx.contentType("application/octet-stream");
            }
            ctx.result(content);
        } catch (IOException e) {
            log.error("Failed to serve allure report file: {}", path, e);
            ctx.status(500).result("Error reading file");
        }
    }
}
