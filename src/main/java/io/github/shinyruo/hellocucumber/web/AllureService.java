package io.github.shinyruo.hellocucumber.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.javalin.http.Context;
import lombok.extern.log4j.Log4j2;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@Log4j2
public class AllureService {

    private static final String ALLURE_RESULTS_DIR = "allure-results";
    private static final String ALLURE_REPORT_DIR = "allure-report";
    private static final int DEFAULT_LIMIT = 50;
    private static final long CACHE_TTL_MS = 5000;
    private static final Pattern UUID_PATTERN =
            Pattern.compile("^[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}$");

    private static final ObjectMapper mapper = new ObjectMapper();

    private final List<Map<String, Object>> historyCache = new CopyOnWriteArrayList<>();
    private volatile long lastCacheUpdate = 0;

    // --- History API ---

    public void listHistory(Context ctx) {
        if (RunService.isRunning()) {
            ctx.status(503).json(Map.of("error", "Test in progress, history unavailable"));
            return;
        }

        refreshCacheIfNeeded();

        int limit = parseParam(ctx.queryParam("limit"), DEFAULT_LIMIT);

        List<Map<String, Object>> data = historyCache.stream()
                .limit(limit)
                .toList();

        ctx.json(Map.of("data", data, "total", historyCache.size()));
    }

    public void getTestDetail(Context ctx) {
        String uuid = ctx.pathParam("uuid");

        if (!UUID_PATTERN.matcher(uuid).matches()) {
            ctx.status(400).json(Map.of("error", "Invalid UUID format"));
            return;
        }

        if (RunService.isRunning()) {
            ctx.status(503).json(Map.of("error", "Test in progress, history unavailable"));
            return;
        }

        String filename = uuid + "-result.json";
        Path filePath = Paths.get(ALLURE_RESULTS_DIR, filename).normalize();
        Path resultsDir = Paths.get(ALLURE_RESULTS_DIR).normalize();

        if (!filePath.startsWith(resultsDir)) {
            ctx.status(403).json(Map.of("error", "Forbidden"));
            return;
        }

        if (!Files.exists(filePath)) {
            ctx.status(404).json(Map.of("error", "Test result not found"));
            return;
        }

        try {
            String content = Files.readString(filePath);
            ctx.contentType("application/json");
            ctx.result(content);
        } catch (IOException e) {
            log.error("Failed to read test result: {}", uuid, e);
            ctx.status(500).json(Map.of("error", "Failed to read test result"));
        }
    }

    // --- Cache ---

    private synchronized void refreshCacheIfNeeded() {
        File dir = new File(ALLURE_RESULTS_DIR);
        if (!dir.exists()) {
            if (!historyCache.isEmpty()) {
                historyCache.clear();
            }
            return;
        }

        if (System.currentTimeMillis() - lastCacheUpdate < CACHE_TTL_MS && !historyCache.isEmpty()) {
            return;
        }

        List<Map<String, Object>> newSummaries = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(dir.toPath(), 1)) {
            paths.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith("-result.json"))
                    .forEach(p -> parseSummary(p, newSummaries));
        } catch (IOException e) {
            log.warn("Failed to scan allure results directory", e);
            return;
        }

        newSummaries.sort(Comparator.<Map<String, Object>>comparingLong(m -> {
            Object v = m.get("start");
            return v instanceof Number ? ((Number) v).longValue() : 0L;
        }).reversed());
        historyCache.clear();
        historyCache.addAll(newSummaries);
        lastCacheUpdate = System.currentTimeMillis();
    }

    private void parseSummary(Path path, List<Map<String, Object>> summaries) {
        try {
            String content = Files.readString(path);
            JsonNode root = mapper.readTree(content);

            String uuid = root.path("uuid").asText("");
            String name = root.path("name").asText("Unknown");
            String status = root.path("status").asText("unknown");
            long start = root.path("start").asLong(0);
            long stop = root.path("stop").asLong(0);
            long duration = stop > start ? stop - start : 0;

            String feature = findLabel(root, "suite");

            summaries.add(Map.of(
                    "uuid", uuid,
                    "name", name,
                    "feature", feature,
                    "status", status,
                    "start", start,
                    "duration", duration
            ));
        } catch (Exception e) {
            log.warn("Skipping malformed result file: {}", path.getFileName());
        }
    }

    private String findLabel(JsonNode root, String name) {
        JsonNode labels = root.path("labels");
        if (labels.isArray()) {
            for (JsonNode label : labels) {
                if (name.equals(label.path("name").asText())) {
                    return label.path("value").asText("");
                }
            }
        }
        return "";
    }

    // --- Allure Report ---

    public void listResults(Context ctx) {
        try {
            File resultsDir = new File(ALLURE_RESULTS_DIR);
            if (!resultsDir.exists() || !resultsDir.isDirectory()) {
                ctx.json(List.of());
                return;
            }

            List<String> jsonFiles = new ArrayList<>();
            try (Stream<Path> paths = Files.walk(Paths.get(ALLURE_RESULTS_DIR), 1)) {
                paths.filter(Files::isRegularFile)
                        .filter(p -> p.toString().endsWith(".json"))
                        .forEach(p -> jsonFiles.add(p.getFileName().toString()));
            }

            ctx.json(jsonFiles);
        } catch (IOException e) {
            log.warn("Failed to list allure results", e);
            ctx.status(500).result("Failed to list allure results: " + e.getMessage());
        }
    }

    public void getResultFile(Context ctx) {
        String filename = ctx.pathParam("filename");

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

        String path = ctx.pathParam("path");
        if (path == null || path.isEmpty() || path.equals("/")) {
            path = "index.html";
        }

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

    // --- Helper ---

    private int parseParam(String value, int defaultValue) {
        if (value == null || value.isBlank()) return defaultValue;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
