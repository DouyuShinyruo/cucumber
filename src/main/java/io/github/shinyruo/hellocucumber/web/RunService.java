package io.github.shinyruo.hellocucumber.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.core.cli.Main;

import java.util.Map;
import java.io.File;
import io.github.shinyruo.hellocucumber.web.dto.StepResultDto;
import io.javalin.http.Context;
import lombok.extern.log4j.Log4j2;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Log4j2
public class RunService {

    private static volatile boolean running = false;
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final ExecutorService executor = Executors.newCachedThreadPool();

    public static boolean isRunning() {
        return running;
    }

    public void runStatus(Context ctx) {
        ctx.json(Map.of("running", running));
    }

    public void streamRun(Context ctx) {
        String featureName = ctx.queryParam("feature");
        String lineParam = ctx.queryParam("line");

        if (featureName == null || featureName.isBlank()) {
            ctx.status(400).result("Missing required parameter: feature");
            return;
        }

        if (running) {
            ctx.status(409).result("A test is already running");
            return;
        }

        // In dev: use file path; in JAR: use classpath resource
        File devPath = new File("src/main/resources/features/" + featureName);
        String featurePath = devPath.exists() ? devPath.getAbsolutePath() : featureName;
        String lineFilter = lineParam != null ? ":" + lineParam : "";

        ctx.contentType("text/event-stream");
        ctx.header("Cache-Control", "no-cache");
        ctx.header("Connection", "keep-alive");

        running = true;
        ResultCollector.reset();

        String[] args = {
                "--glue", "io.github.shinyruo.hellocucumber.stepdefs",
                "--plugin", ResultCollector.class.getName(),
                "--plugin", "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm",
                featurePath + lineFilter
        };

        // Run Cucumber on dedicated thread
        ClassLoader appClassLoader = RunService.class.getClassLoader();
        CompletableFuture.runAsync(() -> {
            ClassLoader originalCl = Thread.currentThread().getContextClassLoader();
            Thread.currentThread().setContextClassLoader(appClassLoader);
            try {
                log.info("[RunService] Starting Cucumber run");
                byte exitCode = Main.run(args, appClassLoader);
                log.info("[RunService] Cucumber run finished with exit code: {}", exitCode);
            } catch (Exception e) {
                log.error("[RunService] Cucumber run failed", e);
                ResultCollector.getEvents().add(StepResultDto.error(e.getMessage()));
            } finally {
                Thread.currentThread().setContextClassLoader(originalCl);
                running = false;
            }
        }, executor);

        // Stream events via SSE — block the request thread directly
        ConcurrentLinkedQueue<StepResultDto> events = ResultCollector.getEvents();
        try {
            var outputStream = ctx.res().getOutputStream();
            // Send initial heartbeat
            outputStream.write("data: {\"type\":\"RUN_START\"}\n\n".getBytes());
            outputStream.flush();

            while (running || !events.isEmpty()) {
                StepResultDto event = events.poll();
                if (event != null) {
                    String json = mapper.writeValueAsString(event);
                    outputStream.write(("data: " + json + "\n\n").getBytes());
                    outputStream.flush();
                } else {
                    try { TimeUnit.MILLISECONDS.sleep(50); } catch (InterruptedException ignored) { break; }
                }
            }
            outputStream.write("data: {\"type\":\"DONE\"}\n\n".getBytes());
            outputStream.flush();
            log.info("[RunService] SSE stream completed");
        } catch (Exception e) {
            log.error("[RunService] SSE stream error", e);
        }
    }
}
