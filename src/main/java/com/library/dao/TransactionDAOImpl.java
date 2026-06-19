package com.library.dao;

import com.library.entity.Transaction;
import com.library.exception.DataAccessException;
import com.library.pool.ConnectionPoolManager;
import com.library.util.ValidationUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TransactionDAOImpl implements TransactionDAO {

    private static final String INSERT =
            "INSERT INTO transactions (book_id, student_id, borrow_date, status) VALUES (?, ?, ?, ?)";
    private static final String SELECT_BY_ID =
            "SELECT id, book_id, student_id, borrow_date, return_date, status FROM transactions WHERE id = ?";
    private static final String SELECT_BY_STUDENT =
            "SELECT id, book_id, student_id, borrow_date, return_date, status FROM transactions WHERE student_id = ?";
    private static final String SELECT_ACTIVE_BY_BOOK =
            "SELECT id, book_id, student_id, borrow_date, return_date, status FROM transactions WHERE book_id = ? AND status = 'BORROWED'";
    private static final String SELECT_ACTIVE_BORROW =
            "SELECT id, book_id, student_id, borrow_date, return_date, status FROM transactions WHERE book_id = ? AND student_id = ? AND status = 'BORROWED'";
    private static final String MARK_RETURNED =
            "UPDATE transactions SET status = 'RETURNED', return_date = ? WHERE id = ? AND status = 'BORROWED'";

    @Override
    public Transaction create(Transaction transaction) {
        ValidationUtil.validateId(transaction.getBookId(), "Book");
        ValidationUtil.validateId(transaction.getStudentId(), "Student");
        try (Connection conn = ConnectionPoolManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, transaction.getBookId());
            ps.setInt(2, transaction.getStudentId());
            ps.setTimestamp(3, Timestamp.valueOf(transaction.getBorrowDate()));
            ps.setString(4, transaction.getStatus().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    transaction.setId(keys.getInt(1));
                }
            }
            return transaction;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to create transaction", e);
        }
    }

    @Override
    public Optional<Transaction> findById(int id) {
        ValidationUtil.validateId(id, "Transaction");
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
            throw new DataAccessException("Failed to find transaction by id", e);
        }
    }

    @Override
    public List<Transaction> findByStudentId(int studentId) {
        ValidationUtil.validateId(studentId, "Student");
        try (Connection conn = ConnectionPoolManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_STUDENT)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Transaction> transactions = new ArrayList<>();
                while (rs.next()) {
                    transactions.add(mapRow(rs));
                }
                return transactions;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find transactions by student", e);
        }
    }

    @Override
    public List<Transaction> findActiveByBookId(int bookId) {
        ValidationUtil.validateId(bookId, "Book");
        try (Connection conn = ConnectionPoolManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ACTIVE_BY_BOOK)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Transaction> transactions = new ArrayList<>();
                while (rs.next()) {
                    transactions.add(mapRow(rs));
                }
                return transactions;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find active transactions for book", e);
        }
    }

    @Override
    public Optional<Transaction> findActiveBorrow(int bookId, int studentId) {
        try (Connection conn = ConnectionPoolManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ACTIVE_BORROW)) {
            ps.setInt(1, bookId);
            ps.setInt(2, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find active borrow", e);
        }
    }

    @Override
    public boolean markReturned(int transactionId) {
        ValidationUtil.validateId(transactionId, "Transaction");
        try (Connection conn = ConnectionPoolManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(MARK_RETURNED)) {
            ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(2, transactionId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to mark transaction returned", e);
        }
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        Timestamp returnTs = rs.getTimestamp("return_date");
        return new Transaction(
                rs.getInt("id"),
                rs.getInt("book_id"),
                rs.getInt("student_id"),
                rs.getTimestamp("borrow_date").toLocalDateTime(),
                returnTs != null ? returnTs.toLocalDateTime() : null,
                Transaction.Status.valueOf(rs.getString("status"))
        );
    }
}
