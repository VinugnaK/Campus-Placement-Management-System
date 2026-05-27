package com.application.project.StudentDriveJob;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/student-drive-jobs")
public class StudentDriveJobController {

    private final StudentDriveJobService service;

    public StudentDriveJobController(StudentDriveJobService service) {
        this.service = service;
    }

    @PostMapping
    public StudentDriveJob create(@RequestBody StudentDriveJob studentDriveJob) {
        return service.create(studentDriveJob);
    }

    @GetMapping
    public List<StudentDriveJob> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public StudentDriveJob getById(@PathVariable Integer id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    public StudentDriveJob update(
            @PathVariable Integer id,
            @RequestBody StudentDriveJob studentDriveJob) {
        return service.update(id, studentDriveJob);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}
