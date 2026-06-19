package com.library.dao;

import com.library.entity.Book;
import com.library.exception.DataAccessException;
import com.library.pool.ConnectionPoolManager;
import com.library.util.ValidationUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDAOImpl implements BookDAO {

    private static final String INSERT =
            "INSERT INTO books (isbn, title, author, total_copies, available_copies) VALUES (?, ?, ?, ?, ?)";
    private static final String SELECT_BY_ID =
            "SELECT id, isbn, title, author, total_copies, available_copies FROM books WHERE id = ?";
    private static final String SELECT_BY_ISBN =
            "SELECT id, isbn, title, author, total_copies, available_copies FROM books WHERE isbn = ?";
    private static final String SELECT_ALL =
            "SELECT id, isbn, title, author, total_copies, available_copies FROM books";
    private static final String SEARCH_BY_TITLE =
            "SELECT id, isbn, title, author, total_copies, available_copies FROM books WHERE title LIKE ?";
    private static final String UPDATE =
            "UPDATE books SET isbn = ?, title = ?, author = ?, total_copies = ?, available_copies = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM books WHERE id = ?";
    private static final String DECREMENT =
            "UPDATE books SET available_copies = available_copies - 1 WHERE id = ? AND available_copies > 0";
    private static final String INCREMENT =
            "UPDATE books SET available_copies = available_copies + 1 WHERE id = ? AND available_copies < total_copies";

    @Override
    public Book create(Book book) {
        ValidationUtil.validateBook(book);
        try (Connection conn = ConnectionPoolManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            ps.setString(3, book.getAuthor());
            ps.setInt(4, book.getTotalCopies());
            ps.setInt(5, book.getAvailableCopies());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    book.setId(keys.getInt(1));
                }
            }
            return book;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to create book", e);
        }
    }

    @Override
    public Optional<Book> findById(int id) {
        ValidationUtil.validateId(id, "Book");
        try (Connection conn = ConnectionPoolManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find book by id", e);
        }
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        try (Connection conn = ConnectionPoolManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ISBN)) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find book by ISBN", e);
        }
    }

    @Override
    public List<Book> findAll() {
        try (Connection conn = ConnectionPoolManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            List<Book> books = new ArrayList<>();
            while (rs.next()) {
                books.add(mapRow(rs));
            }
            return books;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to list books", e);
        }
    }

    @Override
    public List<Book> searchByTitle(String keyword) {
        try (Connection conn = ConnectionPoolManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(SEARCH_BY_TITLE)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                List<Book> books = new ArrayList<>();
                while (rs.next()) {
                    books.add(mapRow(rs));
                }
                return books;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to search books", e);
        }
    }

    @Override
    public boolean update(Book book) {
        ValidationUtil.validateBook(book);
        ValidationUtil.validateId(book.getId(), "Book");
        try (Connection conn = ConnectionPoolManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            ps.setString(3, book.getAuthor());
            ps.setInt(4, book.getTotalCopies());
            ps.setInt(5, book.getAvailableCopies());
            ps.setInt(6, book.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update book", e);
        }
    }

    @Override
    public boolean delete(int id) {
        ValidationUtil.validateId(id, "Book");
        try (Connection conn = ConnectionPoolManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete book", e);
        }
    }

    @Override
    public boolean decrementAvailableCopies(int bookId) {
        ValidationUtil.validateId(bookId, "Book");
        try (Connection conn = ConnectionPoolManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(DECREMENT)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to decrement available copies", e);
        }
    }

    @Override
    public boolean incrementAvailableCopies(int bookId) {
        ValidationUtil.validateId(bookId, "Book");
        try (Connection conn = ConnectionPoolManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(INCREMENT)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to increment available copies", e);
        }
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        return new Book(
                rs.getInt("id"),
                rs.getString("isbn"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getInt("total_copies"),
                rs.getInt("available_copies")
        );
    }
}
