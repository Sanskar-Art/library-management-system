package com.library.dao;

import com.library.entity.Student;

import java.util.List;
import java.util.Optional;

public interface StudentDAO {

    Student create(Student student);

    Optional<Student> findById(int id);

    Optional<Student> findByStudentId(String studentId);

    List<Student> findAll();

    boolean update(Student student);

    boolean delete(int id);
}
