package io.github.shinyruo.hellocucumber;

import com.google.inject.Guice;
import io.github.shinyruo.hellocucumber.fw.ConfigWatcher;
import io.github.shinyruo.hellocucumber.fw.GuiceModule;
import io.github.shinyruo.hellocucumber.fw.PropertiesHandler;
import io.github.shinyruo.hellocucumber.web.WebServer;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class Application {
    public static void main(String[] args) {
        var injector = Guice.createInjector(new GuiceModule());
        PropertiesHandler propertiesHandler = injector.getInstance(PropertiesHandler.class);
        int port = Integer.parseInt(System.getProperty("server.port",
                propertiesHandler.getProperties().getProperty("server.port", "7000")));
        log.info("Starting server on port: {}", port);

        ConfigWatcher configWatcher = new ConfigWatcher(propertiesHandler);
        configWatcher.start();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("Shutting down...");
            configWatcher.stop();
        }));

        WebServer webServer = new WebServer();
        webServer.start(port);
        webServer.registerRoutes();
    }
}
