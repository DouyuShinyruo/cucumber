package io.github.shinyruo.hellocucumber.fw;

import lombok.extern.log4j.Log4j2;

import java.io.IOException;
import java.nio.file.*;
import java.util.concurrent.TimeUnit;

@Log4j2
public class ConfigWatcher {

    private final PropertiesHandler propertiesHandler;
    private final WatchService watchService;
    private final Thread watchThread;
    private volatile boolean running = true;
    private static final long DEBOUNCE_MS = 500;

    public ConfigWatcher(PropertiesHandler propertiesHandler) {
        this.propertiesHandler = propertiesHandler;
        WatchService ws = null;
        try {
            Path profilesDir = ResourceFilesHandler.getProfilesDirPath();
            if (profilesDir == null || !Files.isDirectory(profilesDir)) {
                log.warn("Profiles directory not accessible, file watching disabled");
                ws = null;
            } else {
                ws = FileSystems.getDefault().newWatchService();
                profilesDir.register(ws, StandardWatchEventKinds.ENTRY_MODIFY);
                log.info("Watching profiles directory: {}", profilesDir);
            }
        } catch (IOException e) {
            log.error("Failed to setup file watcher, file watching disabled", e);
        }
        this.watchService = ws;
        this.watchThread = new Thread(this::watchLoop, "config-watcher");
        this.watchThread.setDaemon(true);
    }

    public void start() {
        if (watchService == null) {
            log.info("Config watcher not started (file watching disabled)");
            return;
        }
        watchThread.start();
    }

    public void stop() {
        running = false;
        if (watchService != null) {
            try {
                watchService.close();
            } catch (IOException e) {
                log.error("Error closing watch service", e);
            }
        }
        if (watchThread != null) {
            watchThread.interrupt();
        }
    }

    private void watchLoop() {
        String targetFile = propertiesHandler.getProfile() + ".yml";
        while (running) {
            try {
                WatchKey key = watchService.poll(2, TimeUnit.SECONDS);
                if (key == null) {
                    continue;
                }
                boolean shouldReload = false;
                for (WatchEvent<?> event : key.pollEvents()) {
                    Path changed = (Path) event.context();
                    if (targetFile.equals(changed.toString())) {
                        shouldReload = true;
                    }
                }
                key.reset();
                if (shouldReload) {
                    log.debug("Detected change in {}", targetFile);
                    // debounce
                    try {
                        Thread.sleep(DEBOUNCE_MS);
                        // drain remaining events
                        while (watchService.poll(200, TimeUnit.MILLISECONDS) != null) {
                            // discard
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                    propertiesHandler.reload();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (ClosedWatchServiceException e) {
                break;
            }
        }
        log.info("Config watcher stopped");
    }
}
