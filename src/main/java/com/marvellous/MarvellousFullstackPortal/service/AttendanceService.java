
package com.marvellous.MarvellousFullstackPortal.service;

import com.marvellous.MarvellousFullstackPortal.Entity.Attendance;
import com.marvellous.MarvellousFullstackPortal.Entity.BatchEntry;
import com.marvellous.MarvellousFullstackPortal.Entity.Student;
import com.marvellous.MarvellousFullstackPortal.Repository.AttendanceRepository;
import com.marvellous.MarvellousFullstackPortal.Repository.BatchEntryRepository;
import com.marvellous.MarvellousFullstackPortal.Repository.StudentRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class AttendanceService
{
    private final AttendanceRepository attendanceRepository;
    private final BatchEntryRepository batchEntryRepository;
    private final StudentRepository studentRepository;

    @Autowired
    public AttendanceService(AttendanceRepository attendanceRepository, BatchEntryRepository batchEntryRepository, StudentRepository studentRepository)
    {
        this.attendanceRepository = attendanceRepository;
        this.batchEntryRepository = batchEntryRepository;
        this.studentRepository = studentRepository;
    }

    public Attendance markAttendance(Attendance attendance)
    {
        // Validate attendance details
        if(attendance == null)
            throw new IllegalArgumentException("Attendance details are required");

        if(attendance.getBatchId() == null)
            throw new IllegalArgumentException("Batch ID is required");

        if(attendance.getFacultyId() == null)
            throw new IllegalArgumentException("Faculty ID is required");

        if(attendance.getDate() == null)
            throw new IllegalArgumentException("Attendance date is required");

        if(attendance.getRecords() == null || attendance.getRecords().isEmpty())
            throw new IllegalArgumentException("Student attendance records are required");

        // 1. Check whether batch exists
        Optional<BatchEntry> batch = batchEntryRepository.findById(attendance.getBatchId());

        if(batch.isEmpty())
        {
            throw new IllegalArgumentException("Batch not found");
        }

        // 2. Check whether faculty is assigned to this batch
        if(batch.get().getFacultyId() == null || !batch.get().getFacultyId().equals(attendance.getFacultyId()))
        {
            throw new IllegalArgumentException("Faculty is not assigned to this batch");
        }

        // 3. Check whether attendance already exists
        if(attendanceRepository.findByBatchIdAndDate(attendance.getBatchId(), attendance.getDate()).isPresent())
        {
            throw new IllegalArgumentException("Attendance already marked for this batch and date");
        }

        // 4. Validate Student IDs
        Set<ObjectId> studentIds = new HashSet<>();

        for(Attendance.StudentAttendance record : attendance.getRecords())
        {
            if(record == null || record.getStudentId() == null || !studentIds.add(record.getStudentId()))
            {
                throw new IllegalArgumentException("Invalid or duplicate student ID");
            }

            Optional<Student> student = studentRepository.findById(record.getStudentId());

            if(student.isEmpty() || !attendance.getBatchId().equals(student.get().getBatchId()))
            {
                throw new IllegalArgumentException("Student does not belong to this batch");
            }

            if(!"PRESENT".equals(record.getStatus()) && !"ABSENT".equals(record.getStatus()))
            {
                throw new IllegalArgumentException("Invalid attendance status");
            }
        }

        //5. Save attendance
        return attendanceRepository.save(attendance);
    }

    // get all attendance records of batch
    public List<Attendance> getAttendanceByBatch(ObjectId batchId)
    {
        return attendanceRepository.findByBatchId(batchId);
    }

    //get attendance of a batch on a particular date
    public Attendance getAttendanceByBatchAndDate(ObjectId batchId, LocalDate date)
    {
        return attendanceRepository.findByBatchIdAndDate(batchId, date).orElse(null);
    }
}
