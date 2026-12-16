package com.marvellous.MarvellousFullstackPortal.service;

import com.marvellous.MarvellousFullstackPortal.Entity.BatchEntry;
import com.marvellous.MarvellousFullstackPortal.Entity.Faculty;
import com.marvellous.MarvellousFullstackPortal.Repository.BatchEntryRepository;
import com.marvellous.MarvellousFullstackPortal.Repository.FacultyRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class BatchEntryService
{
    @Autowired
    private BatchEntryRepository batchEntryRepository;

    @Autowired
    private FacultyRepository facultyRepository;

    // C-> Create -> POST
    // U -> Update -> PUT
    public void saveEntry(BatchEntry batchEntry)
    {
        batchEntryRepository.save(batchEntry);
    }

    // R-> Read -> GET
    public List<BatchEntry> getAll()
    {
        return batchEntryRepository.findAll();
    }

    // R-> Read -> GET
    public Optional<BatchEntry>findById(ObjectId id)
    {
        return batchEntryRepository.findById(id);
    }

    // D- > Delete -> DELETE
    public void deleteById(ObjectId id)
    {
        batchEntryRepository.deleteById(id);
    }

    public boolean assignFaculty(ObjectId batchId, ObjectId facultyId)
    {
        Optional<BatchEntry> batch = batchEntryRepository.findById(batchId);

        Optional<Faculty> faculty = facultyRepository.findById(facultyId);

        if(batch.isPresent() && faculty.isPresent())
        {
            BatchEntry batchEntry = batch.get();

            batchEntry.setFacultyId(facultyId);

            batchEntryRepository.save(batchEntry);

            return true;
        }

        return false;
    }



}
