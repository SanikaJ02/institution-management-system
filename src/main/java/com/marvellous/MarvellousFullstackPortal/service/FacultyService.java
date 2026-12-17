
package com.marvellous.MarvellousFullstackPortal.service;

import com.marvellous.MarvellousFullstackPortal.Entity.Faculty;
import com.marvellous.MarvellousFullstackPortal.Entity.User;
import com.marvellous.MarvellousFullstackPortal.Entity.Role;
import com.marvellous.MarvellousFullstackPortal.Repository.FacultyRepository;
import com.marvellous.MarvellousFullstackPortal.Repository.BatchEntryRepository;
import com.marvellous.MarvellousFullstackPortal.Repository.UserRepository;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FacultyService
{
    private final FacultyRepository facultyRepository;
    private final BatchEntryRepository batchEntryRepository;
    private final UserRepository userRepository;

    @Autowired
    public FacultyService(FacultyRepository facultyRepository,
                          BatchEntryRepository batchEntryRepository,
                          UserRepository userRepository)
    {
        this.facultyRepository = facultyRepository;
        this.batchEntryRepository = batchEntryRepository;
        this.userRepository = userRepository;
    }

    // C-> Create -> POST
    public Faculty addFaculty(Faculty faculty)
    {
        validateFaculty(faculty);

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
        if(id == null || !ObjectId.isValid(id))
            throw new IllegalArgumentException("Invalid Faculty ID");

        return facultyRepository.findById(new ObjectId(id))
                .orElseThrow(() ->
                        new IllegalArgumentException("Faculty not found"));
    }

    // Update Faculty
    public Faculty updateFaculty(String id, Faculty faculty)
    {
        validateFaculty(faculty);

        Faculty existingFaculty = getFacultyById(id);

        existingFaculty.setName(faculty.getName());
        existingFaculty.setEmail(faculty.getEmail());
        existingFaculty.setPhone(faculty.getPhone());
        existingFaculty.setQualification(faculty.getQualification());
        existingFaculty.setSpecialization(faculty.getSpecialization());
        existingFaculty.setExperience(faculty.getExperience());

        return facultyRepository.save(existingFaculty);
    }

    // Delete Faculty
    public void deleteFaculty(String id)
    {
        if(id == null || !ObjectId.isValid(id))
            throw new IllegalArgumentException("Invalid Faculty ID");

        ObjectId facultyId = new ObjectId(id);

        if(!facultyRepository.existsById(facultyId))
            throw new IllegalArgumentException("Faculty not found");

        if(batchEntryRepository.existsByFacultyId(facultyId))
            throw new IllegalArgumentException(
                    "Cannot delete faculty assigned to a batch");

        Optional<User> facultyUser =
                userRepository.findByReferenceIdAndRole(
                        facultyId, Role.FACULTY);

        facultyUser.ifPresent(user ->
                userRepository.deleteById(user.getId()));

        facultyRepository.deleteById(facultyId);
    }

    // Validate Faculty Details
    private void validateFaculty(Faculty faculty)
    {
        if(faculty == null)
            throw new IllegalArgumentException("Faculty details are required");

        if(faculty.getName() == null || faculty.getName().isBlank())
            throw new IllegalArgumentException("Faculty name is required");

        if(faculty.getEmail() == null || faculty.getEmail().isBlank())
            throw new IllegalArgumentException("Faculty email is required");

        if(faculty.getPhone() == null || faculty.getPhone().isBlank())
            throw new IllegalArgumentException("Faculty phone is required");

        if(faculty.getQualification() == null ||
                faculty.getQualification().isBlank())
            throw new IllegalArgumentException("Faculty qualification is required");

        if(faculty.getSpecialization() == null ||
                faculty.getSpecialization().isBlank())
            throw new IllegalArgumentException("Faculty specialization is required");

        if(faculty.getExperience() < 0)
            throw new IllegalArgumentException("Experience cannot be negative");
    }
}
