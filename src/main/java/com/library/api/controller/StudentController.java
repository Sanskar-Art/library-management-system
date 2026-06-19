package com.library.api.controller;

import com.library.api.dto.MessageResponse;
import com.library.api.dto.StudentRequest;
import com.library.entity.Student;
import com.library.service.LibraryService;
import io.javalin.Javalin;
import io.javalin.http.Context;

import java.util.List;

public class StudentController {

    private final LibraryService service;

    public StudentController(LibraryService service) {
        this.service = service;
    }

    public void register(Javalin app) {
        app.get("/api/students", this::getAll);
        app.get("/api/students/{id}", this::getById);
        app.post("/api/students", this::create);
        app.put("/api/students/{id}", this::update);
        app.delete("/api/students/{id}", this::delete);
    }

    private void getAll(Context ctx) {
        List<Student> students = service.getAllStudents();
        ctx.json(students);
    }

    private void getById(Context ctx) {
        int id = parseId(ctx.pathParam("id"));
        ctx.json(service.getStudent(id));
    }

    private void create(Context ctx) {
        StudentRequest request = ctx.bodyAsClass(StudentRequest.class);
        Student created = service.addStudent(request.toEntity());
        ctx.status(201).json(created);
    }

    private void update(Context ctx) {
        int id = parseId(ctx.pathParam("id"));
        StudentRequest request = ctx.bodyAsClass(StudentRequest.class);
        service.updateStudent(request.toEntity(id));
        ctx.json(service.getStudent(id));
    }

    private void delete(Context ctx) {
        int id = parseId(ctx.pathParam("id"));
        service.deleteStudent(id);
        ctx.json(new MessageResponse("Student deleted successfully"));
    }

    private int parseId(String raw) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid id: " + raw);
        }
    }
}
