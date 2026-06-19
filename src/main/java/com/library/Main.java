package com.library;

import com.library.entity.Book;
import com.library.entity.Student;
import com.library.exception.BookNotAvailableException;
import com.library.exception.LibraryException;
import com.library.pool.ConnectionPoolManager;
import com.library.service.LibraryService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Entry point demonstrating CRUD operations and concurrent book borrowing
 * using ExecutorService with per-book ReentrantLock synchronization.
 */
public class Main {

    public static void main(String[] args) {
        LibraryService service = new LibraryService();

        System.out.println("=== Library Management System ===\n");

        runCrudDemo(service);
        runConcurrentBorrowDemo(service);

        ConnectionPoolManager.getInstance().shutdown();
        System.out.println("\nConnection pool shut down. Done.");
    }

    private static void runCrudDemo(LibraryService service) {
        System.out.println("--- CRUD Demo ---");

        System.out.println("\nAll books:");
        service.getAllBooks().forEach(book -> System.out.println("  " + book));

        System.out.println("\nSearch 'Java':");
        service.searchBooks("Java").forEach(book -> System.out.println("  " + book));

        System.out.println("\nAll students:");
        service.getAllStudents().forEach(student -> System.out.println("  " + student));
    }

    /**
     * Simulates multiple students racing to borrow the last copy of "Design Patterns"
     * (book id=3, only 1 copy in seed data). Exactly one should succeed.
     */
    private static void runConcurrentBorrowDemo(LibraryService service) {
        System.out.println("\n--- Concurrent Borrow Demo ---");

        final int designPatternsBookId = 3;
        Book bookBefore = service.getBook(designPatternsBookId);
        System.out.println("Target book: " + bookBefore);
        System.out.println("Spawning 5 threads — only 1 should borrow the last copy.\n");

        List<Student> students = service.getAllStudents();
        ExecutorService executor = Executors.newFixedThreadPool(5);
        List<Callable<String>> tasks = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            Student student = students.get(i % students.size());
            tasks.add(() -> {
                String threadName = Thread.currentThread().getName();
                try {
                    service.borrowBook(designPatternsBookId, student.getId());
                    return threadName + " | SUCCESS — " + student.getName() + " borrowed the book";
                } catch (BookNotAvailableException e) {
                    return threadName + " | DENIED  — " + student.getName() + ": " + e.getMessage();
                } catch (LibraryException e) {
                    return threadName + " | ERROR   — " + e.getMessage();
                }
            });
        }

        try {
            List<Future<String>> results = executor.invokeAll(tasks);
            int successCount = 0;
            for (Future<String> future : results) {
                String line = future.get();
                System.out.println(line);
                if (line.contains("SUCCESS")) {
                    successCount++;
                }
            }
            System.out.println("\nSuccessful borrows: " + successCount + " (expected: 1)");

            Book bookAfter = service.getBook(designPatternsBookId);
            System.out.println("Book after race: " + bookAfter);

            // Return the book so the database stays consistent for re-runs
            Student winner = students.get(0);
            for (Student s : students) {
                try {
                    service.returnBook(designPatternsBookId, s.getId());
                    winner = s;
                    break;
                } catch (LibraryException ignored) {
                    // not this student
                }
            }
            System.out.println("Returned book (student: " + winner.getName() + ")");
        } catch (Exception e) {
            System.err.println("Concurrent demo failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}
