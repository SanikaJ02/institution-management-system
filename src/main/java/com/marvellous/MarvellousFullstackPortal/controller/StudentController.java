package com.marvellous.MarvellousFullstackPortal.controller;

import com.marvellous.MarvellousFullstackPortal.Entity.Student;
import com.marvellous.MarvellousFullstackPortal.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/student")
public class StudentController
{
    private final StudentService studentService;

    @Autowired
    public StudentController(StudentService studentService)
    {
        this.studentService=studentService;
    }

    // http://localhost:8080/student
    // C -> POST
    @PostMapping
    public Student addStudent(@RequestBody Student student)
    {
        return studentService.addStudent(student);
    }

    // R -> GET
    // http://localhost:8080/student
    @GetMapping
    public List<Student>getAllStudents()
    {
        return studentService.getAllStudents();
    }
}
