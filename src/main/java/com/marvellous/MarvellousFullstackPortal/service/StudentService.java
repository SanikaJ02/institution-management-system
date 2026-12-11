package com.marvellous.MarvellousFullstackPortal.service;

import com.marvellous.MarvellousFullstackPortal.Entity.Student;
import com.marvellous.MarvellousFullstackPortal.Repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService
{
    private final StudentRepository studentRepository;

    @Autowired
    public StudentService(StudentRepository studentRepository)
    {
        this.studentRepository = studentRepository;
    }

    // C-> Create -> POST
    public Student addStudent(Student student)
    {
        return studentRepository.save(student);
    }

    // R -> Read -> GET
    public List<Student> getAllStudents()
    {
        return studentRepository.findAll();
    }
}
