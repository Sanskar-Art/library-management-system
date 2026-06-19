package com.library.api.exception;

import com.library.api.dto.ErrorResponse;
import com.library.exception.BookNotAvailableException;
import com.library.exception.BookNotFoundException;
import com.library.exception.DataAccessException;
import com.library.exception.LibraryException;
import com.library.exception.StudentNotFoundException;
import com.library.exception.ValidationException;
import io.javalin.Javalin;
import io.javalin.http.Context;

public final class GlobalExceptionHandler {

    private GlobalExceptionHandler() {
    }

    public static void register(Javalin app) {
        app.exception(BookNotFoundException.class, (e, ctx) ->
                respond(ctx, 404, e.getMessage()));
        app.exception(StudentNotFoundException.class, (e, ctx) ->
                respond(ctx, 404, e.getMessage()));
        app.exception(ValidationException.class, (e, ctx) ->
                respond(ctx, 400, e.getMessage()));
        app.exception(BookNotAvailableException.class, (e, ctx) ->
                respond(ctx, 409, e.getMessage()));
        app.exception(LibraryException.class, (e, ctx) ->
                respond(ctx, 422, e.getMessage()));
        app.exception(DataAccessException.class, (e, ctx) ->
                respond(ctx, 500, "A database error occurred"));
        app.exception(IllegalArgumentException.class, (e, ctx) ->
                respond(ctx, 400, e.getMessage()));
        app.exception(Exception.class, (e, ctx) ->
                respond(ctx, 500, "Internal server error"));
    }

    private static void respond(Context ctx, int status, String message) {
        ctx.status(status).json(new ErrorResponse(message, status));
    }
}
