package com.library.util;

import com.library.entity.Book;
import com.library.entity.Student;
import com.library.exception.ValidationException;

public final class ValidationUtil {

    private ValidationUtil() {
    }

    public static void validateBook(Book book) {
        if (book == null) {
            throw new ValidationException("Book cannot be null");
        }
        if (isBlank(book.getIsbn())) {
            throw new ValidationException("ISBN is required");
        }
        if (isBlank(book.getTitle())) {
            throw new ValidationException("Book title is required");
        }
        if (isBlank(book.getAuthor())) {
            throw new ValidationException("Book author is required");
        }
        if (book.getTotalCopies() < 1) {
            throw new ValidationException("Total copies must be at least 1");
        }
    }

    public static void validateStudent(Student student) {
        if (student == null) {
            throw new ValidationException("Student cannot be null");
        }
        if (isBlank(student.getStudentId())) {
            throw new ValidationException("Student ID is required");
        }
        if (isBlank(student.getName())) {
            throw new ValidationException("Student name is required");
        }
        if (isBlank(student.getEmail()) || !student.getEmail().contains("@")) {
            throw new ValidationException("Valid email is required");
        }
    }

    public static void validateId(int id, String entityName) {
        if (id <= 0) {
            throw new ValidationException(entityName + " ID must be positive");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
