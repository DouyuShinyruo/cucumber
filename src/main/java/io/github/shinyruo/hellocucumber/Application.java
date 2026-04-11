package io.github.shinyruo.hellocucumber;

import com.google.inject.Guice;
import io.github.shinyruo.hellocucumber.fw.GuiceModule;
import io.github.shinyruo.hellocucumber.web.WebServer;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class Application {
    public static void main(String[] args) {
        Guice.createInjector(new GuiceModule());
        WebServer webServer = new WebServer();
        webServer.start(7000);
        webServer.registerRoutes();
    }
}
