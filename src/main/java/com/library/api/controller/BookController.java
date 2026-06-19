package com.library.api.controller;

import com.library.api.dto.BookRequest;
import com.library.api.dto.MessageResponse;
import com.library.entity.Book;
import com.library.service.LibraryService;
import io.javalin.Javalin;
import io.javalin.http.Context;

import java.util.List;

public class BookController {

    private final LibraryService service;

    public BookController(LibraryService service) {
        this.service = service;
    }

    public void register(Javalin app) {
        app.get("/api/books", this::getAll);
        app.get("/api/books/search", this::search);
        app.get("/api/books/{id}", this::getById);
        app.post("/api/books", this::create);
        app.put("/api/books/{id}", this::update);
        app.delete("/api/books/{id}", this::delete);
    }

    private void getAll(Context ctx) {
        List<Book> books = service.getAllBooks();
        ctx.json(books);
    }

    private void search(Context ctx) {
        String keyword = ctx.queryParam("q");
        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("Query parameter 'q' is required");
        }
        ctx.json(service.searchBooks(keyword.trim()));
    }

    private void getById(Context ctx) {
        int id = parseId(ctx.pathParam("id"));
        ctx.json(service.getBook(id));
    }

    private void create(Context ctx) {
        BookRequest request = ctx.bodyAsClass(BookRequest.class);
        Book created = service.addBook(request.toEntity());
        ctx.status(201).json(created);
    }

    private void update(Context ctx) {
        int id = parseId(ctx.pathParam("id"));
        BookRequest request = ctx.bodyAsClass(BookRequest.class);
        service.updateBook(request.toEntity(id));
        ctx.json(service.getBook(id));
    }

    private void delete(Context ctx) {
        int id = parseId(ctx.pathParam("id"));
        service.deleteBook(id);
        ctx.json(new MessageResponse("Book deleted successfully"));
    }

    private int parseId(String raw) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid id: " + raw);
        }
    }
}
