package com.library.dao;

import com.library.entity.Transaction;

import java.util.List;
import java.util.Optional;

public interface TransactionDAO {

    Transaction create(Transaction transaction);

    Optional<Transaction> findById(int id);

    List<Transaction> findByStudentId(int studentId);

    List<Transaction> findActiveByBookId(int bookId);

    Optional<Transaction> findActiveBorrow(int bookId, int studentId);

    boolean markReturned(int transactionId);
}
