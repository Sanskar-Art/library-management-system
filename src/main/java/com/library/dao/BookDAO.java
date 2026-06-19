package com.library.dao;

import com.library.entity.Book;

import java.util.List;
import java.util.Optional;

public interface BookDAO {

    Book create(Book book);

    Optional<Book> findById(int id);

    Optional<Book> findByIsbn(String isbn);

    List<Book> findAll();

    List<Book> searchByTitle(String keyword);

    boolean update(Book book);

    boolean delete(int id);

    boolean decrementAvailableCopies(int bookId);

    boolean incrementAvailableCopies(int bookId);
}
