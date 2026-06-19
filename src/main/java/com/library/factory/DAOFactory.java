package com.library.factory;

import com.library.dao.BookDAO;
import com.library.dao.BookDAOImpl;
import com.library.dao.StudentDAO;
import com.library.dao.StudentDAOImpl;
import com.library.dao.TransactionDAO;
import com.library.dao.TransactionDAOImpl;

/**
 * Factory that returns the correct DAO implementation,
 * decoupling business logic from persistence details.
 */
public final class DAOFactory {

    private static volatile DAOFactory instance;

    private DAOFactory() {
    }

    public static DAOFactory getInstance() {
        if (instance == null) {
            synchronized (DAOFactory.class) {
                if (instance == null) {
                    instance = new DAOFactory();
                }
            }
        }
        return instance;
    }

    public BookDAO getBookDAO() {
        return new BookDAOImpl();
    }

    public StudentDAO getStudentDAO() {
        return new StudentDAOImpl();
    }

    public TransactionDAO getTransactionDAO() {
        return new TransactionDAOImpl();
    }
}
