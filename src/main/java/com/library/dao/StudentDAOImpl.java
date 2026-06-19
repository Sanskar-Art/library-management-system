package com.library.dao;

import com.library.entity.Student;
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

public class StudentDAOImpl implements StudentDAO {

    private static final String INSERT =
            "INSERT INTO students (student_id, name, email) VALUES (?, ?, ?)";
    private static final String SELECT_BY_ID =
            "SELECT id, student_id, name, email FROM students WHERE id = ?";
    private static final String SELECT_BY_STUDENT_ID =
            "SELECT id, student_id, name, email FROM students WHERE student_id = ?";
    private static final String SELECT_ALL =
            "SELECT id, student_id, name, email FROM students";
    private static final String UPDATE =
            "UPDATE students SET student_id = ?, name = ?, email = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM students WHERE id = ?";

    @Override
    public Student create(Student student) {
        ValidationUtil.validateStudent(student);
        try (Connection conn = ConnectionPoolManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, student.getStudentId());
            ps.setString(2, student.getName());
            ps.setString(3, student.getEmail());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    student.setId(keys.getInt(1));
                }
            }
            return student;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to create student", e);
        }
    }

    @Override
    public Optional<Student> findById(int id) {
        ValidationUtil.validateId(id, "Student");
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
            throw new DataAccessException("Failed to find student by id", e);
        }
    }

    @Override
    public Optional<Student> findByStudentId(String studentId) {
        try (Connection conn = ConnectionPoolManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_STUDENT_ID)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find student by student ID", e);
        }
    }

    @Override
    public List<Student> findAll() {
        try (Connection conn = ConnectionPoolManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            List<Student> students = new ArrayList<>();
            while (rs.next()) {
                students.add(mapRow(rs));
            }
            return students;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to list students", e);
        }
    }

    @Override
    public boolean update(Student student) {
        ValidationUtil.validateStudent(student);
        ValidationUtil.validateId(student.getId(), "Student");
        try (Connection conn = ConnectionPoolManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, student.getStudentId());
            ps.setString(2, student.getName());
            ps.setString(3, student.getEmail());
            ps.setInt(4, student.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update student", e);
        }
    }

    @Override
    public boolean delete(int id) {
        ValidationUtil.validateId(id, "Student");
        try (Connection conn = ConnectionPoolManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete student", e);
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("student_id"),
                rs.getString("name"),
                rs.getString("email")
        );
    }
}
