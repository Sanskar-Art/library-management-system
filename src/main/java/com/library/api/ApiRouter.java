package com.library.api;

import com.library.api.controller.BookController;
import com.library.api.controller.StudentController;
import com.library.api.controller.TransactionController;
import com.library.api.exception.GlobalExceptionHandler;
import com.library.service.LibraryService;
import io.javalin.Javalin;

import java.util.Map;

public final class ApiRouter {

    private ApiRouter() {
    }

    public static void register(Javalin app, LibraryService service) {
        new BookController(service).register(app);
        new StudentController(service).register(app);
        new TransactionController(service).register(app);

        app.get("/api/health", ctx -> ctx.json(Map.of("status", "UP")));
    }
}
