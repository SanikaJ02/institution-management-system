
package com.marvellous.MarvellousFullstackPortal.service;

import com.marvellous.MarvellousFullstackPortal.Entity.Student;
import com.marvellous.MarvellousFullstackPortal.Entity.BatchEntry;
import com.marvellous.MarvellousFullstackPortal.Repository.StudentRepository;
import com.marvellous.MarvellousFullstackPortal.Repository.BatchEntryRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import org.bson.types.ObjectId;

@Service
public class StudentService
{
    private final StudentRepository studentRepository;
    private final BatchEntryRepository batchEntryRepository;

    @Autowired
    public StudentService(StudentRepository studentRepository,
                          BatchEntryRepository batchEntryRepository)
    {
        this.studentRepository = studentRepository;
        this.batchEntryRepository = batchEntryRepository;
    }

    // C -> Create student and enrol in batch
    public Student addStudent(Student student)
    {
        Optional<BatchEntry> batch =
                batchEntryRepository.findById(student.getBatchId());

        if(batch.isPresent())
        {
            return studentRepository.save(student);
        }

        return null;
    }

    // R -> Read all students
    public List<Student> getAllStudents()
    {
        return studentRepository.findAll();
    }

    // R -> Read students belonging to a particular batch
    public List<Student> getStudentsByBatchId(ObjectId batchId)
    {
        return studentRepository.findByBatchId(batchId);
    }
}
