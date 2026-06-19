package com.library.api.dto;

import com.library.entity.Student;

public record StudentRequest(
        String studentId,
        String name,
        String email
) {
    public Student toEntity() {
        return new Student(studentId, name, email);
    }

    public Student toEntity(int id) {
        Student student = toEntity();
        student.setId(id);
        return student;
    }
}
