package com.library.service;

import com.library.dao.BookDAO;
import com.library.dao.StudentDAO;
import com.library.dao.TransactionDAO;
import com.library.entity.Book;
import com.library.entity.Student;
import com.library.entity.Transaction;
import com.library.exception.BookNotAvailableException;
import com.library.exception.BookNotFoundException;
import com.library.exception.LibraryException;
import com.library.exception.StudentNotFoundException;
import com.library.factory.DAOFactory;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Business layer: CRUD operations plus thread-safe borrow/return.
 * Per-book locks prevent two threads from claiming the last available copy.
 */
public class LibraryService {

    private final BookDAO bookDAO;
    private final StudentDAO studentDAO;
    private final TransactionDAO transactionDAO;
    private final Map<Integer, ReentrantLock> bookLocks = new ConcurrentHashMap<>();

    public LibraryService() {
        DAOFactory factory = DAOFactory.getInstance();
        this.bookDAO = factory.getBookDAO();
        this.studentDAO = factory.getStudentDAO();
        this.transactionDAO = factory.getTransactionDAO();
    }

    public LibraryService(BookDAO bookDAO, StudentDAO studentDAO, TransactionDAO transactionDAO) {
        this.bookDAO = bookDAO;
        this.studentDAO = studentDAO;
        this.transactionDAO = transactionDAO;
    }

    // --- Book CRUD ---

    public Book addBook(Book book) {
        return bookDAO.create(book);
    }

    public Book getBook(int id) {
        return bookDAO.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Book not found: id=" + id));
    }

    public List<Book> getAllBooks() {
        return bookDAO.findAll();
    }

    public List<Book> searchBooks(String keyword) {
        return bookDAO.searchByTitle(keyword);
    }

    public boolean updateBook(Book book) {
        if (!bookDAO.findById(book.getId()).isPresent()) {
            throw new BookNotFoundException("Book not found: id=" + book.getId());
        }
        return bookDAO.update(book);
    }

    public boolean deleteBook(int id) {
        if (!bookDAO.findById(id).isPresent()) {
            throw new BookNotFoundException("Book not found: id=" + id);
        }
        return bookDAO.delete(id);
    }

    // --- Student CRUD ---

    public Student addStudent(Student student) {
        return studentDAO.create(student);
    }

    public Student getStudent(int id) {
        return studentDAO.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found: id=" + id));
    }

    public Student getStudentByCode(String studentId) {
        return studentDAO.findByStudentId(studentId)
                .orElseThrow(() -> new StudentNotFoundException("Student not found: " + studentId));
    }

    public List<Student> getAllStudents() {
        return studentDAO.findAll();
    }

    public boolean updateStudent(Student student) {
        if (!studentDAO.findById(student.getId()).isPresent()) {
            throw new StudentNotFoundException("Student not found: id=" + student.getId());
        }
        return studentDAO.update(student);
    }

    public boolean deleteStudent(int id) {
        if (!studentDAO.findById(id).isPresent()) {
            throw new StudentNotFoundException("Student not found: id=" + id);
        }
        return studentDAO.delete(id);
    }

    // --- Borrow / Return (thread-safe) ---

    public Transaction borrowBook(int bookId, int studentId) {
        ReentrantLock lock = bookLocks.computeIfAbsent(bookId, id -> new ReentrantLock());
        lock.lock();
        try {
            Book book = bookDAO.findById(bookId)
                    .orElseThrow(() -> new BookNotFoundException("Book not found: id=" + bookId));

            if (!studentDAO.findById(studentId).isPresent()) {
                throw new StudentNotFoundException("Student not found: id=" + studentId);
            }

            if (book.getAvailableCopies() <= 0) {
                throw new BookNotAvailableException(
                        "No copies available for '" + book.getTitle() + "' (ISBN: " + book.getIsbn() + ")");
            }

            if (!bookDAO.decrementAvailableCopies(bookId)) {
                throw new BookNotAvailableException(
                        "Could not borrow '" + book.getTitle() + "' — last copy was taken by another user");
            }

            return transactionDAO.create(new Transaction(bookId, studentId));
        } finally {
            lock.unlock();
        }
    }

    public boolean returnBook(int bookId, int studentId) {
        ReentrantLock lock = bookLocks.computeIfAbsent(bookId, id -> new ReentrantLock());
        lock.lock();
        try {
            Transaction active = transactionDAO.findActiveBorrow(bookId, studentId)
                    .orElseThrow(() -> new LibraryException(
                            "No active borrow found for student " + studentId + " and book " + bookId));

            if (!transactionDAO.markReturned(active.getId())) {
                throw new LibraryException("Failed to mark transaction as returned");
            }

            if (!bookDAO.incrementAvailableCopies(bookId)) {
                throw new LibraryException("Failed to restore book availability");
            }

            return true;
        } finally {
            lock.unlock();
        }
    }

    public List<Transaction> getStudentTransactions(int studentId) {
        return transactionDAO.findByStudentId(studentId);
    }
}
