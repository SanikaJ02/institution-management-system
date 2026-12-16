package com.marvellous.MarvellousFullstackPortal.service;

import com.marvellous.MarvellousFullstackPortal.Entity.Faculty;
import com.marvellous.MarvellousFullstackPortal.Repository.FacultyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FacultyService
{
    @Autowired
    private FacultyRepository facultyRepository;

    // C-> Create -> POST
    public Faculty addFaculty(Faculty faculty)
    {
        return facultyRepository.save(faculty);
    }

    // R -> Read -> GET
    public List<Faculty> getAllFaculty()
    {
        return facultyRepository.findAll();
    }

    // Get Faculty By ID
    public Faculty getFacultyById(String id)
    {
        return facultyRepository.findById(new org.bson.types.ObjectId(id))
                .orElse(null);
    }

    // Update Faculty
    public Faculty updateFaculty(String id, Faculty faculty)
    {
        Faculty existingFaculty = getFacultyById(id);

        if(existingFaculty != null)
        {
            existingFaculty.setName(faculty.getName());
            existingFaculty.setEmail(faculty.getEmail());
            existingFaculty.setPhone(faculty.getPhone());
            existingFaculty.setQualification(faculty.getQualification());
            existingFaculty.setSpecialization(faculty.getSpecialization());
            existingFaculty.setExperience(faculty.getExperience());

            return facultyRepository.save(existingFaculty);
        }

        return null;
    }

    // Delete Faculty
    public void deleteFaculty(String id)
    {
        facultyRepository.deleteById(new org.bson.types.ObjectId(id));
    }
}

