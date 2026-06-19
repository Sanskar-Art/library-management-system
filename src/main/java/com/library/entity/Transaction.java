package com.library.entity;

import java.time.LocalDateTime;
import java.util.Objects;

public class Transaction {

    public enum Status {
        BORROWED, RETURNED
    }

    private int id;
    private int bookId;
    private int studentId;
    private LocalDateTime borrowDate;
    private LocalDateTime returnDate;
    private Status status;

    public Transaction() {
    }

    public Transaction(int bookId, int studentId) {
        this.bookId = bookId;
        this.studentId = studentId;
        this.borrowDate = LocalDateTime.now();
        this.status = Status.BORROWED;
    }

    public Transaction(int id, int bookId, int studentId,
                       LocalDateTime borrowDate, LocalDateTime returnDate, Status status) {
        this.id = id;
        this.bookId = bookId;
        this.studentId = studentId;
        this.borrowDate = borrowDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public LocalDateTime getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(LocalDateTime borrowDate) {
        this.borrowDate = borrowDate;
    }

    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDateTime returnDate) {
        this.returnDate = returnDate;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Transaction that = (Transaction) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Transaction{id=" + id + ", bookId=" + bookId + ", studentId=" + studentId
                + ", status=" + status + ", borrowDate=" + borrowDate + "}";
    }
}
