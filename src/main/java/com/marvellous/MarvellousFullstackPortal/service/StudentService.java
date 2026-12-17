
package com.marvellous.MarvellousFullstackPortal.service;

import com.marvellous.MarvellousFullstackPortal.Entity.Student;
import com.marvellous.MarvellousFullstackPortal.Entity.BatchEntry;
import com.marvellous.MarvellousFullstackPortal.Entity.User;
import com.marvellous.MarvellousFullstackPortal.Entity.Role;

import com.marvellous.MarvellousFullstackPortal.Repository.StudentRepository;
import com.marvellous.MarvellousFullstackPortal.Repository.BatchEntryRepository;
import com.marvellous.MarvellousFullstackPortal.Repository.PaymentRepository;
import com.marvellous.MarvellousFullstackPortal.Repository.AttendanceRepository;
import com.marvellous.MarvellousFullstackPortal.Repository.UserRepository;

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
    private final PaymentRepository paymentRepository;
    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;

    @Autowired
    public StudentService(StudentRepository studentRepository,
                          BatchEntryRepository batchEntryRepository,
                          PaymentRepository paymentRepository,
                          AttendanceRepository attendanceRepository,
                          UserRepository userRepository)
    {
        this.studentRepository = studentRepository;
        this.batchEntryRepository = batchEntryRepository;
        this.paymentRepository = paymentRepository;
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
    }

    // Create Student and Enroll in Batch
    public Student addStudent(Student student)
    {
        if(student == null)
            throw new IllegalArgumentException("Student details are required");

        if(student.getName() == null ||
                student.getName().isBlank())
            throw new IllegalArgumentException("Student name is required");

        if(student.getEmail() == null ||
                student.getEmail().isBlank())
            throw new IllegalArgumentException("Student email is required");

        if(student.getPhone() == null ||
                student.getPhone().isBlank())
            throw new IllegalArgumentException("Student phone is required");

        if(student.getBatchId() == null)
            throw new IllegalArgumentException("Batch ID is required");

        student.setName(student.getName().trim());
        student.setEmail(student.getEmail().trim().toLowerCase());
        student.setPhone(student.getPhone().trim());

        if(studentRepository.findByEmail(student.getEmail()).isPresent())
            throw new IllegalArgumentException("Email already registered");

        Optional<BatchEntry> batch =
                batchEntryRepository.findById(student.getBatchId());

        if(batch.isEmpty())
            throw new IllegalArgumentException("Batch not found");

        return studentRepository.save(student);
    }

    // Get All Students
    public List<Student> getAllStudents()
    {
        return studentRepository.findAll();
    }

    // Get Students By Batch ID
    public List<Student> getStudentsByBatchId(ObjectId batchId)
    {
        if(batchId == null)
            throw new IllegalArgumentException("Batch ID is required");

        if(!batchEntryRepository.existsById(batchId))
            throw new IllegalArgumentException("Batch not found");

        return studentRepository.findByBatchId(batchId);
    }

    // Delete Student
    public void deleteStudent(String id)
    {
        if(id == null || !ObjectId.isValid(id))
            throw new IllegalArgumentException("Invalid Student ID");

        ObjectId studentId = new ObjectId(id);

        if(!studentRepository.existsById(studentId))
            throw new IllegalArgumentException("Student not found");

        if(paymentRepository.existsByStudentId(studentId))
            throw new IllegalArgumentException(
                    "Cannot delete student because payment records exist");

        if(attendanceRepository.existsByRecordsStudentId(studentId))
            throw new IllegalArgumentException(
                    "Cannot delete student because attendance records exist");

        studentRepository.deleteById(studentId);

        Optional<User> studentUser =
                userRepository.findByReferenceIdAndRole(
                        studentId, Role.STUDENT);

        studentUser.ifPresent(user ->
                userRepository.deleteById(user.getId()));
    }
}
