
package com.marvellous.MarvellousFullstackPortal.controller;

import com.marvellous.MarvellousFullstackPortal.Entity.Faculty;
import com.marvellous.MarvellousFullstackPortal.service.FacultyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/faculty")
public class FacultyController
{
    @Autowired
    private FacultyService facultyService;

    // CREATE - POST
    @PostMapping
    public Faculty addFaculty(@RequestBody Faculty faculty)
    {
        return facultyService.addFaculty(faculty);
    }

    // READ - GET ALL
    @GetMapping
    public List<Faculty> getAllFaculty()
    {
        return facultyService.getAllFaculty();
    }

    // READ - GET BY ID
    @GetMapping("/{id}")
    public Faculty getFacultyById(@PathVariable String id)
    {
        return facultyService.getFacultyById(id);
    }

    // UPDATE - PUT
    @PutMapping("/{id}")
    public Faculty updateFaculty(@PathVariable String id,
                                 @RequestBody Faculty faculty)
    {
        return facultyService.updateFaculty(id, faculty);
    }

    // DELETE - DELETE
    @DeleteMapping("/{id}")
    public void deleteFaculty(@PathVariable String id)
    {
        facultyService.deleteFaculty(id);
    }
}
