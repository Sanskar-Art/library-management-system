package com.library.api.dto;

import com.library.entity.Book;

public record BookRequest(
        String isbn,
        String title,
        String author,
        int totalCopies,
        Integer availableCopies
) {
    public Book toEntity() {
        Book book = new Book(isbn, title, author, totalCopies);
        if (availableCopies != null) {
            book.setAvailableCopies(availableCopies);
        }
        return book;
    }

    public Book toEntity(int id) {
        Book book = toEntity();
        book.setId(id);
        return book;
    }
}
