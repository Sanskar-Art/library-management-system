package com.library.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.library.api.exception.GlobalExceptionHandler;
import com.library.pool.ConnectionPoolManager;
import com.library.service.LibraryService;
import io.javalin.Javalin;
import io.javalin.json.JavalinJackson;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * REST API entry point. Starts a Javalin HTTP server on port 8080 (configurable).
 */
public class LibraryApiServer {

    public static void main(String[] args) {
        int port = loadPort();
        LibraryService service = new LibraryService();

        Javalin app = Javalin.create(config -> {
            config.jsonMapper(new JavalinJackson(createObjectMapper(), false));
            config.showJavalinBanner = false;
        });

        ApiRouter.register(app, service);
        GlobalExceptionHandler.register(app);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            app.stop();
            ConnectionPoolManager.getInstance().shutdown();
        }));

        app.start(port);
        System.out.println("Library REST API running at http://localhost:" + port);
        System.out.println("Health check: http://localhost:" + port + "/api/health");
    }

    private static ObjectMapper createObjectMapper() {
        return new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    private static int loadPort() {
        Properties props = new Properties();
        try (InputStream in = LibraryApiServer.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load application.properties", e);
        }
        return Integer.parseInt(props.getProperty("server.port", "8080"));
    }
}
