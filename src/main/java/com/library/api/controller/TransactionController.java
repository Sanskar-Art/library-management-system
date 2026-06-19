package com.library.api.controller;

import com.library.api.dto.BorrowRequest;
import com.library.api.dto.MessageResponse;
import com.library.entity.Transaction;
import com.library.service.LibraryService;
import io.javalin.Javalin;
import io.javalin.http.Context;

import java.util.List;

public class TransactionController {

    private final LibraryService service;

    public TransactionController(LibraryService service) {
        this.service = service;
    }

    public void register(Javalin app) {
        app.post("/api/transactions/borrow", this::borrow);
        app.post("/api/transactions/return", this::returnBook);
        app.get("/api/students/{id}/transactions", this::getByStudent);
    }

    private void borrow(Context ctx) {
        BorrowRequest request = ctx.bodyAsClass(BorrowRequest.class);
        Transaction transaction = service.borrowBook(request.bookId(), request.studentId());
        ctx.status(201).json(transaction);
    }

    private void returnBook(Context ctx) {
        BorrowRequest request = ctx.bodyAsClass(BorrowRequest.class);
        service.returnBook(request.bookId(), request.studentId());
        ctx.json(new MessageResponse("Book returned successfully"));
    }

    private void getByStudent(Context ctx) {
        int studentId = parseId(ctx.pathParam("id"));
        List<Transaction> transactions = service.getStudentTransactions(studentId);
        ctx.json(transactions);
    }

    private int parseId(String raw) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid id: " + raw);
        }
    }
}
