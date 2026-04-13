package io.github.shinyruo.hellocucumber.web;

import java.util.List;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class WebServer {

    private final FeatureService featureService;
    private final AllureService allureService;
    private Javalin app;

    public WebServer() {
        this.featureService = new FeatureService();
        this.allureService = new AllureService();
    }

    public void start(int port) {
        app = Javalin.create(this::configure).start(port);
        log.info("Web server started on http://localhost:{}", port);
    }

    public void stop() {
        if (app != null) {
            app.stop();
            log.info("Web server stopped");
        }
    }

    private void configure(JavalinConfig config) {
        config.staticFiles.add("/web", io.javalin.http.staticfiles.Location.CLASSPATH);
        config.plugins.register(new io.javalin.plugin.bundled.CorsPlugin(
                List.of(c -> c.anyHost())
        ));
    }

    public void registerRoutes() {
        app.get("/", ctx -> ctx.redirect("/index.html"));
        app.get("/api/features", featureService::listFeatures);
        app.get("/api/features/{name}", featureService::getFeature);
        app.get("/api/run/stream", new RunService()::streamRun);
        app.get("/api/run/status", new RunService()::runStatus);
        app.get("/api/agents", featureService::listAgents);
        app.get("/api/results/history", allureService::listHistory);
        app.get("/api/results/{uuid}", allureService::getTestDetail);
        app.get("/api/allure/results", allureService::listResults);
        app.get("/api/allure/results/{filename}", allureService::getResultFile);
        app.post("/api/allure/generate", allureService::generateReport);
        app.get("/api/allure/report", allureService::serveReport);
        app.get("/api/allure/report/{path}", allureService::serveReport);
    }
}
